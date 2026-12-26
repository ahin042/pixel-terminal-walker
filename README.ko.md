# Pixel Walker

[English](README.md) | **한국어**

직접 그린 16×16 픽셀 캐릭터가 IDE 터미널 위쪽 테두리를 걸어 다니는 JetBrains IDE 플러그인입니다.
IntelliJ IDEA, WebStorm 등 2024.2 이상의 IntelliJ 기반 IDE에서 쓸 수 있습니다.

<img width="494" alt="그리기 판, 색상, 캐릭터 목록이 있는 Pixel Walker 패널" src="docs/images/panel.png" />

## 설치

### 직접 빌드해서 설치

```bash
./gradlew buildPlugin
```

IDE에서 **Settings → Plugins → ⚙ → Install Plugin from Disk…**를 열고
`build/distributions/pixel-walker-<버전>.zip`을 고릅니다.

### 시험용 IDE에서 실행

```bash
./gradlew runIde
```

JDK 21이 필요합니다. 나머지는 Gradle Wrapper가 내려받습니다.

## 사용법

왼쪽 사이드바 위쪽의 캐릭터 아이콘을 누르면 **내 캐릭터** 패널이 열립니다. 터미널을 열면 선택한 캐릭터가 그 위를 걷습니다.

| 패널에서 | 하는 일 |
|---------|---|
| 그리기 판 | 칠하는 즉시 걷는 캐릭터에 반영되고 자동으로 저장됩니다. |
| 판 아래 도구 | 펜, 지우개, 스포이트, 되돌리기, 다시 하기, 그리기 판 비우기. 한 번 끈 전체가 되돌리기 1번입니다. |
| 색상 | 기본 16색과 최근에 쓴 색 3개. `+`를 누르면 다른 색을 직접 고릅니다. |
| 캐릭터 | 누르면 선택, `+`는 새로 그리기, `×`는 삭제. 삭제한 뒤 5초 안에 되돌릴 수 있습니다. |
| 터미널 위에서 걷기 | 걷기를 켜고 끕니다. |
| ⋮ → 기본 캐릭터 다시 불러오기 | 내가 그린 캐릭터는 그대로 두고 새싹, 고양이, 머그컵을 다시 추가합니다. |

패널을 닫아도 계속 걷고, 터미널을 닫으면 함께 숨습니다. 마우스 클릭과 키보드 입력은 막지 않습니다.

## 저장 위치

IDE 설정 폴더의 `options/pixelWalker.xml`에 저장되며 모든 프로젝트가 함께 씁니다. IDE마다 파일이 따로 있습니다.

## 빌드

```bash
./gradlew build          # 컴파일과 전체 테스트
./gradlew buildPlugin    # build/distributions/*.zip
./gradlew verifyPlugin   # IDEA 2024.2.6, IDEA 2026.3, WebStorm 2026.3 호환성 검사
```

## 라이선스

MIT 라이선스입니다. 자세한 내용은 [`LICENSE`](LICENSE)를 보세요.
