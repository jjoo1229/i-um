package com.ium.api.museum;

import com.ium.api.artwork.Artwork;
import com.ium.api.artwork.ArtworkAudioGuide;
import com.ium.api.artwork.ArtworkAudioGuideRepository;
import com.ium.api.artwork.ArtworkRepository;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import javax.sound.sampled.AudioSystem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
class DemoAssetPreparationService {
    private static final String MODE = "EASY";
    private static final String VOICE = "Sohee";

    private final KcisaCollectionImportService importer;
    private final ArtworkRepository artworks;
    private final ArtworkAudioGuideRepository audioGuides;
    private final String qwenTtsBaseUrl;
    private final String publicBaseUrl;

    DemoAssetPreparationService(
            KcisaCollectionImportService importer,
            ArtworkRepository artworks,
            ArtworkAudioGuideRepository audioGuides,
            @Value("${app.tts.qwen.base-url:http://127.0.0.1:8766}") String qwenTtsBaseUrl,
            @Value("${app.public-base-url:http://192.168.33.118:8080}") String publicBaseUrl
    ) {
        this.importer = importer;
        this.artworks = artworks;
        this.audioGuides = audioGuides;
        this.qwenTtsBaseUrl = qwenTtsBaseUrl;
        this.publicBaseUrl = publicBaseUrl;
    }

    @Transactional
    DemoPrepareResult prepare(int importCount, int audioCount) {
        KcisaCollectionImportService.ImportResult importResult = importCount > 0
                ? importer.importPage(1, importCount)
                : null;
        List<Artwork> imported = artworks.findAll().stream()
                .filter(artwork -> StringUtils.hasText(artwork.getSource()))
                .toList();

        int cachedImages = 0;
        int imageLimit = importCount > 0 ? importCount : 100;
        for (Artwork artwork : imported.stream().limit(imageLimit).toList()) {
            if (cacheImage(artwork)) {
                cachedImages++;
            }
        }

        List<Artwork> audioTargets = imported.stream()
                .filter(artwork -> StringUtils.hasText(artwork.getImageUrl()) || StringUtils.hasText(artwork.getLocalImageUrl()))
                .limit(audioCount)
                .toList();

        int generatedAudio = 0;
        for (Artwork artwork : audioTargets) {
            String script = docentScript(artwork);
            String textHash = sha256(script);
            ArtworkAudioGuide existing = audioGuides.findByArtworkIdAndModeAndVoice(artwork.getId(), MODE, VOICE).orElse(null);
            if (existing != null && textHash.equals(existing.getTextHash())) {
                continue;
            }
            AudioFile audioFile = generateAudio(artwork.getId(), script);
            if (existing == null) {
                audioGuides.save(new ArtworkAudioGuide(
                        artwork,
                        MODE,
                        VOICE,
                        script,
                        audioFile.url(),
                        audioFile.durationMs(),
                        textHash,
                        Instant.now()
                ));
            } else {
                existing.update(script, audioFile.url(), audioFile.durationMs(), textHash, Instant.now());
                audioGuides.save(existing);
            }
            generatedAudio++;
        }

        return new DemoPrepareResult(
                importResult == null ? 0 : importResult.importedCount(),
                imported.size(),
                cachedImages,
                audioTargets.size(),
                generatedAudio,
                audioTargets.stream().map(Artwork::getId).toList()
        );
    }

    private boolean cacheImage(Artwork artwork) {
        if (!StringUtils.hasText(artwork.getImageUrl())) {
            return false;
        }
        try {
            byte[] data = requestBytes(artwork.getImageUrl(), "image/*");
            String extension = extension(artwork.getImageUrl());
            Path output = Path.of("uploads", "artworks", artwork.getId() + extension);
            Files.createDirectories(output.getParent());
            Files.write(output, data);
            String url = publicBaseUrl + "/uploads/artworks/" + output.getFileName();
            artwork.updateCachedImages(url, url);
            artworks.save(artwork);
            return true;
        } catch (IOException exception) {
            return false;
        }
    }

    private AudioFile generateAudio(String artworkId, String script) {
        try {
            byte[] audio = postJsonForBytes(
                    qwenTtsBaseUrl + "/tts",
                    "{\"text\":\"" + escapeJson(script) + "\"}"
            );
            Path output = Path.of("uploads", "audio", artworkId + "-" + MODE.toLowerCase() + ".wav");
            Files.createDirectories(output.getParent());
            Files.write(output, audio);
            Integer durationMs = wavDurationMs(audio);
            return new AudioFile(publicBaseUrl + "/uploads/audio/" + output.getFileName(), durationMs);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Qwen TTS generation failed: " + exception.getMessage(), exception);
        }
    }

    private byte[] requestBytes(String url, String accept) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(30_000);
        connection.setRequestProperty("Accept", accept);
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        connection.setRequestProperty("Referer", "https://www.museum.go.kr/");
        try {
            if (connection.getResponseCode() < 200 || connection.getResponseCode() >= 300) {
                throw new IOException("HTTP " + connection.getResponseCode());
            }
            return connection.getInputStream().readAllBytes();
        } finally {
            connection.disconnect();
        }
    }

    private byte[] postJsonForBytes(String url, String body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(300_000);
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        connection.setRequestProperty("Accept", "audio/wav");
        connection.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
        try {
            if (connection.getResponseCode() < 200 || connection.getResponseCode() >= 300) {
                String error = connection.getErrorStream() == null
                        ? ""
                        : new String(connection.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
                throw new IOException("HTTP " + connection.getResponseCode() + " " + error);
            }
            return connection.getInputStream().readAllBytes();
        } finally {
            connection.disconnect();
        }
    }

    private String docentScript(Artwork artwork) {
        String period = valueOr(artwork.getPeriod(), "시대 정보가 분명하지 않은");
        String material = valueOr(artwork.getMaterialDetail(), valueOr(artwork.getMaterial(), "재질 정보가 제한적인"));
        String category = valueOr(artwork.getCategory(), "소장품");
        String size = valueOr(artwork.getSizing(), "크기 정보는 확인이 필요한");
        return """
                지금 보실 작품은 '%s'입니다.
                먼저 전체 형태를 천천히 훑어보세요. 이 작품은 %s 작품으로 기록되어 있고, 분류상 %s에 가깝습니다.
                다음으로 표면과 재질감을 살펴보시면 좋습니다. 현재 메타데이터에는 재질이 %s로 정리되어 있어, 빛을 받는 표면의 질감과 윤곽을 함께 관찰할 수 있습니다.
                크기는 %s 작품으로 기록되어 있습니다. 사진이나 화면에서는 실제 규모가 잘 느껴지지 않을 수 있으니, 형태의 비례와 세부 장식이 어디에 집중되어 있는지 차분히 따라가 보세요.
                마지막으로 이 작품의 설명을 떠올려 보겠습니다. %s
                """.formatted(
                artwork.getTitle(),
                period,
                category,
                material,
                size,
                artwork.getSummary()
        ).replaceAll("\\s+", " ").trim();
    }

    private String valueOr(String value, String fallback) {
        return StringUtils.hasText(value) ? value.trim() : fallback;
    }

    private String extension(String url) {
        String clean = url.split("\\?")[0].toLowerCase();
        if (clean.endsWith(".png")) {
            return ".png";
        }
        if (clean.endsWith(".webp")) {
            return ".webp";
        }
        return ".jpg";
    }

    private Integer wavDurationMs(byte[] data) {
        try (var stream = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data))) {
            long frames = stream.getFrameLength();
            float frameRate = stream.getFormat().getFrameRate();
            if (frames <= 0 || frameRate <= 0) {
                return null;
            }
            return Math.toIntExact(Math.round(frames * 1000.0 / frameRate));
        } catch (Exception exception) {
            return null;
        }
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }
    }

    private String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    record DemoPrepareResult(
            int importedCount,
            int totalImportedArtworkCount,
            int cachedImageCount,
            int audioTargetCount,
            int generatedAudioCount,
            List<String> audioArtworkIds
    ) {
    }

    private record AudioFile(String url, Integer durationMs) {
    }
}
