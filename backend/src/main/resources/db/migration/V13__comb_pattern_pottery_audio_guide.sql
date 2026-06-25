insert into artwork_audio_guide (
    artwork_id,
    mode,
    voice,
    script,
    audio_url,
    duration_ms,
    text_hash,
    generated_at
) values (
    'comb-pattern-pottery',
    'EASY',
    'Sohee',
    '지금 보실 작품은 ''빗살무늬토기''입니다. 먼저 전체 형태를 천천히 살펴보세요. 입구는 넓고 몸체는 아래로 갈수록 좁아지며, 바닥은 뾰족하게 마무리되어 있습니다. 이 형태는 오늘날의 그릇처럼 평평한 바닥에 놓기보다는, 모래나 흙 속에 꽂아 세워 쓰기 알맞았을 것으로 보입니다. 표면을 보면 빗 같은 도구로 누르거나 그어서 만든 반복적인 선무늬가 보입니다. 단순한 장식처럼 보이지만, 일정한 방향과 간격을 따라 이어지는 무늬는 신석기시대 사람들이 생활 도구에도 리듬과 질서를 담았다는 점을 보여줍니다. 이 토기는 흙을 빚고 불에 구워 만든 생활용 그릇으로, 곡식이나 음식을 담거나 조리하는 데 사용되었을 가능성이 큽니다. 빗살무늬토기를 볼 때는 완벽하게 매끈한 형태보다, 손으로 빚은 흙의 두께와 표면의 선, 그리고 뾰족한 바닥이 만들어 내는 실용성을 함께 떠올려 보시면 좋습니다. 작은 무늬 하나하나가 오래전 사람들의 손길과 생활 방식을 전해 주는 단서입니다.',
    'http://192.168.33.118:8080/uploads/audio/comb-pattern-pottery-easy.wav',
    69520,
    '76df4857b46300f771b690980db76b18309557ab9a998283d7f14e24489f1ab8',
    now()
) on conflict (artwork_id, mode, voice) do update set
    script = excluded.script,
    audio_url = excluded.audio_url,
    duration_ms = excluded.duration_ms,
    text_hash = excluded.text_hash,
    generated_at = excluded.generated_at;
