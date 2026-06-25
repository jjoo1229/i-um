package com.ium.api.user;

import com.ium.api.artwork.Artwork;
import com.ium.api.history.ArtworkNoteRepository;
import com.ium.api.history.ViewingHistory;
import com.ium.api.history.ViewingHistoryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
@Tag(name = "사용자", description = "MVP용 현재 사용자와 관람 이력 조회 API")
public class UserController {
    private final UserRepository users;
    private final ViewingHistoryRepository viewingHistory;
    private final ArtworkNoteRepository artworkNotes;

    public UserController(UserRepository users, ViewingHistoryRepository viewingHistory, ArtworkNoteRepository artworkNotes) {
        this.users = users;
        this.viewingHistory = viewingHistory;
        this.artworkNotes = artworkNotes;
    }

    @GetMapping
    @Operation(summary = "내 정보 조회", description = "MVP용 사용자 헤더를 기준으로 현재 사용자 정보를 조회합니다.")
    UserAccount me(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId
    ) {
        return users.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));
    }

    @GetMapping("/viewing-history")
    @Operation(summary = "내 관람 이력 조회", description = "MVP용 사용자 헤더를 기준으로 작품 관람 이력을 최신순으로 조회합니다.")
    List<ViewingHistoryResponse> history(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId
    ) {
        return viewingHistory.findByUserAccountIdOrderByViewedAtDesc(userId)
                .stream()
                .map(history -> {
                    String note = artworkNotes.findByUserAccountIdAndArtworkId(userId, history.getArtwork().getId())
                            .map(com.ium.api.history.ArtworkNote::getNote)
                            .orElse("");
                    return new ViewingHistoryResponse(
                            history.getId(),
                            history.getArtwork(),
                            history.getViewedAt().toString(),
                            history.getSource(),
                            !note.isBlank(),
                            note
                    );
                })
                .toList();
    }

    @DeleteMapping("/viewing-history/{artworkId}")
    @Transactional
    void deleteHistory(
            @Parameter(description = "MVP용 데모 사용자 ID", example = "demo-user")
            @RequestHeader(name = "X-Demo-User-Id", defaultValue = "demo-user") String userId,
            @PathVariable("artworkId") String artworkId
    ) {
        viewingHistory.deleteByUserAccountIdAndArtworkId(userId, artworkId);
    }

    record ViewingHistoryResponse(
            Long id,
            Artwork artwork,
            String viewedAt,
            String source,
            boolean hasNote,
            String note
    ) {
    }
}
