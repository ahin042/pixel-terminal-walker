# Pixel Walker

[English](README.md) | 한국어

[![Build](https://github.com/ahin042/pixel-terminal-walker/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/ahin042/pixel-terminal-walker/actions/workflows/build.yml)

픽셀 캐릭터를 그리면 터미널 위를 걸어 다닙니다.

![터미널 위쪽을 걷는 픽셀 캐릭터](docs/images/walking.png)

IntelliJ 기반 IDE의 옆 패널에서 16x16 캐릭터를 그리면, 일하는 동안 그 캐릭터가 터미널 위쪽 테두리를 왔다 갔다 하는 플러그인입니다.

- 2024.2 이상의 IntelliJ 기반 IDE에서 동작합니다.
- 한국어와 영어를 지원합니다. IDE가 한국어면 한국어로, 아니면 영어로 나옵니다.
- 칠하는 즉시 걷는 캐릭터에 반영되고 자동으로 저장됩니다.
- 캐릭터를 클릭하면 점프합니다. 캐릭터가 없는 곳의 클릭과 키보드 입력은 막지 않습니다.

## 설치

아직 JetBrains Marketplace에 올리지 않아서 직접 빌드해 설치합니다. JDK 21이 필요합니다.

1. 플러그인 파일을 만듭니다.

   ```bash
   ./gradlew buildPlugin
   ```

2. IDE에서 `Settings > Plugins`를 열고, 톱니바퀴 메뉴에서 `Install Plugin from Disk...`를 고릅니다.
3. `build/distributions`에 생긴 zip 파일을 고릅니다.

## 그리기

왼쪽 사이드바 위쪽의 캐릭터 아이콘을 누르면 `내 캐릭터` 패널이 열립니다.

<img width="494" alt="그리기 판, 색상, 캐릭터 목록이 있는 내 캐릭터 패널" src="docs/images/panel.png" />

그리기 판 아래 도구는 왼쪽부터 다음과 같습니다.

| 도구 | 하는 일 |
|---|---|
| 펜 | 고른 색으로 칠하기 |
| 지우개 | 칸을 다시 투명하게 만들기 |
| 스포이트 | 그리기 판에서 색을 고른 뒤 펜으로 돌아가기 |
| 되돌리기, 다시 하기 | 한 번 끈 전체가 1단계 |
| 그리기 판 비우기 | 모두 지우기 (되돌릴 수 있음) |

기본 색은 16개입니다. 최근에 쓴 색 3개 옆의 `+`를 누르면 다른 색을 직접 고를 수 있습니다.

## 캐릭터

새싹, 고양이, 머그컵이 기본으로 들어 있습니다. 패널 아래쪽 목록에서 고르고 관리합니다.

| 동작 | 결과 |
|---|---|
| 캐릭터 클릭 | 그 캐릭터를 그리고 걷게 하기 |
| `+` 클릭 | 새 캐릭터 그리기 |
| 마우스를 올리고 `×` 클릭 | 삭제 (5초 안에 되돌릴 수 있음) |
| `⋮` > `기본 캐릭터 다시 불러오기` | 내가 그린 캐릭터는 그대로 두고 기본 캐릭터 3개를 다시 추가 |

## 걷기

터미널을 열면 선택한 캐릭터가 걷기 시작합니다. 양쪽 끝에서 돌아서고, 패널을 닫아도 계속 걸으며, 터미널을 닫으면 함께 숨습니다. 패널 맨 아래 `터미널 위에서 걷기` 스위치로 켜고 끕니다.

캐릭터를 클릭하면 점프하고, 공중에서 한 번 더 클릭하면 2단 점프합니다.

## 저장 위치

IDE 설정 폴더의 `options/pixelWalker.xml`에 저장됩니다. 모든 프로젝트가 함께 쓰고, IDE마다 파일이 따로 있습니다.

## 개인정보

어떤 정보도 모으지 않고 네트워크에 연결하지도 않습니다.

## 개발

| 명령 | 하는 일 |
|---|---|
| `./gradlew runIde` | 플러그인이 설치된 IDE 실행 |
| `./gradlew build` | 빌드와 테스트 |
| `./gradlew verifyPlugin` | IntelliJ IDEA 2024.2.6, IntelliJ IDEA 2026.3, WebStorm 2026.3과의 호환성 검사 |

`verifyPlugin`은 처음 실행할 때 IDE를 내려받아서 시간이 걸립니다.

코드는 `src/main/kotlin/io/github/ahin042/pixelwalker`에 있습니다.

| 폴더 | 내용 |
|---|---|
| `model` | 캐릭터와 기본 캐릭터, 저장 |
| `draw` | 그리기 판, 도구, 색상 |
| `panel` | 옆 패널과 캐릭터 목록 |
| `walk` | 터미널 위 걷기 |

## 라이선스

[MIT](LICENSE)
