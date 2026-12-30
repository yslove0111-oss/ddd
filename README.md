# 예성지피티 (YESUNG GPT)

Galaxy S25용 카카오톡 명령어 기반 무료 로컬 AI 자동응답 앱.

## 목표
- 카카오톡 알림 메시지 본문에 `/예성지피티`가 포함된 경우에만 반응
- 유료 API 및 유료 클라우드 추론 사용 금지
- LiteRT-LM으로 기기 안에서 모델 추론
- 카카오톡 알림이 인라인 답장(RemoteInput)을 제공할 때만 답변 전송
- 명령어가 없는 대화는 무시

## 현재 버전: 0.3.0
- 로컬 `.litertlm` 모델 가져오기
- LiteRT-LM Kotlin 런타임 연결
- Snapdragon 8 Elite용 Qualcomm NPU 우선 실행
- NPU 초기화 실패 시 GPU, CPU 순서로 재시도
- GitHub Actions에서 공식 LiteRT 샘플의 Qualcomm 런타임 라이브러리를 APK에 포함
- AI 단독 답변 진단 및 카카오톡 알림 감지 기록
- 모델이 없거나 생성/전송 단계에 오류가 발생하면 임의 답장 전송 금지

## 로컬 모델 설정
1. Hugging Face의 [Gemma3-1B-IT LiteRT 모델](https://huggingface.co/litert-community/Gemma3-1B-IT)을 엽니다.
2. Gemma 사용 조건과 라이선스를 직접 확인하고 동의해야 파일을 받을 수 있습니다.
3. Galaxy S25 (Snapdragon 8 Elite / SM8750)용 모델 `Gemma3-1B-IT_q4_ekv1280_sm8750.litertlm` (약 689 MB)을 내려받습니다.
4. 예성지피티 앱에서 '로컬 AI 모델 파일 가져오기'를 눌러 해당 파일을 선택합니다.
5. 알림 접근 설정에서 예성지피티를 허용합니다.

모델은 인터넷 AI 서버로 전송되지 않고 기기 안에서 실행됩니다. 모델 파일은 최초 한 번 직접 다운로드해야 합니다.

## 제한 및 검증 필요
- Android 알림 접근은 카카오톡 알림이 제공한 메시지 텍스트만 읽습니다. 전체 채팅 기록을 읽지는 않습니다.
- 답장 RemoteInput이 알림에 제공되지 않으면 자동 전송할 수 없습니다.
- 카카오톡 버전, 채팅 유형, 알림 설정에 따라 인라인 답장 지원 여부가 달라질 수 있습니다.
- Gemma 1B는 경량 모델이므로 ChatGPT급 추론·한국어 대화 품질을 보장하지 않습니다.
- 실제 Galaxy S25에서 NPU 모델 초기화, 추론, 발열·배터리·메모리, 카카오톡 전송 테스트가 필요합니다.
- 모델이 준비되지 않았거나 오류가 발생하면 임의의 답장을 보내지 않습니다.

No paid API key, cloud inference, NOUS connection, or external AI server is used.
