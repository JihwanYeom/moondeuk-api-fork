# Moondeuk API

노션 페이지·업로드 파일 같은 학습 소스에서 퀴즈를 만들어 복습하게 해주는 서비스.

## Language

### Review (복습)

**Quiz**:
질문(question)과 정답(answer) 한 쌍으로 이루어진 복습 단위. 질문과 정답은 빈 값이 될 수 없다.

**QuizFolder**:
하나의 소스(source)에서 생성된 퀴즈들의 묶음. 소유자(owner)와 소스 정보를 가지며, 생성 시점에 최소 1개의 유효한 퀴즈를 가져야 한다.
_Avoid_: 퀴즈셋, 문제집

**QuizDraft**:
아직 id도 소속 폴더도 없는, 검증 전의 퀴즈 초안(질문+정답 쌍). LLM 응답을 파싱한 직후의 형태.
_Avoid_: QuizDto, QuizItem

**Source**:
퀴즈의 출처가 되는 원본 콘텐츠. 종류는 SourceType(NOTION, FILE)으로 구분한다.
