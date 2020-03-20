# MirimPC 실행 안내

좌석 선택과 결제 과정을 보려면 **자동 시연**을 실행하세요. 회원가입부터 직접 입력하려면 [전체 메뉴 실행](#전체-메뉴-실행)에 필요한 MySQL 설정을 먼저 마쳐야 합니다.

## 자동 시연

Java 11 이상이 필요합니다. 터미널에서 `README.md`가 있는 폴더로 이동해 실행하세요.

```sh
java -jar docs/MirimDemo.jar
```

입력은 자동으로 진행됩니다. 17번 좌석과 3번 요금제를 선택하고 현금 5,000원을 내면 다음 두 줄이 표시됩니다.

```text
결제 금액은3000원 입니다
거스름돈은 2000원 입니다
```

[전체 출력과 비교하기](console.txt)

### 요금과 거스름돈 테스트

```sh
java -jar docs/MirimDemo.jar --test
```

다섯 요금제의 가격과 카드 결제 화면에 표시되는 금액을 확인합니다. 현금 결제는 요금과 같은 금액을 냈을 때, 더 냈을 때, 부족해서 다시 입력했을 때를 검사합니다. 모두 통과하면 다음 문구가 나옵니다.

```text
PASS | 5 rates, card, exact cash, change, insufficient cash + retry
```

## 소스에서 빌드하기

Windows에서 JDK 21로 빌드하려면 프로젝트 폴더에서 PowerShell을 열고 아래 명령을 실행하세요. 컴파일한 클래스 파일은 `out/`에 저장됩니다.

```powershell
javac --release 11 -encoding UTF-8 -d out (Get-ChildItem -File *.java).FullName demo/MirimDemo.java
java -cp out MirimDemo
java -cp out MirimDemo --test
```

## 전체 메뉴 실행

[Pcroom](../Pcroom.java)에서 프로그램을 시작하면 회원, 비회원, 회원가입 중 하나를 직접 선택할 수 있습니다. MySQL 8.0과 MySQL Connector/J 드라이버가 필요합니다.

> SQL 파일에는 기존 테이블을 삭제하는 `DROP TABLE`과 회원 데이터가 들어 있습니다. 실습용 DB에서 아래의 테이블 생성 구문만 사용하세요. 회원가입 시 비밀번호가 평문으로 저장되므로 가상의 계정과 실습 전용 비밀번호를 사용하세요.

1. 실습용 MySQL에 빈 `java` 데이터베이스를 만들고 `USE java;`로 선택합니다. [회원](../java_member.sql#L25-L31), [비회원](../java_nomember.sql#L25-L28), [좌석](../java_seat.sql#L25-L28) 파일에서 각각 `CREATE TABLE`로 시작해 세미콜론으로 끝나는 구문만 실행합니다.
2. 별도 실습 폴더에 최상위 Java 파일 8개와 `demo/` 폴더를 복사합니다. `Login.java`, `member.java`, `Signup.java`, `Nomember.java`, `Seat.java`의 `URL`, `USERNAME`, `PASSWORD`를 실습용 DB에 맞게 설정합니다. 로컬 DB 주소의 예는 `jdbc:mysql://localhost:3306/java`입니다.
3. 실습 폴더에서 [빌드 명령](#소스에서-빌드하기)의 첫 줄을 실행합니다. 아래의 드라이버 경로를 내려받은 JAR 파일 경로로 바꿔 실행합니다.

```powershell
$driver = 'C:\drivers\mysql-connector-j.jar'
java -cp "out;$driver" Pcroom
```

처음 실행한다면 `3.회원가입`으로 실습용 계정을 만든 뒤 로그인하세요. 가입 없이 진행하려면 `2.비회원`을 선택하고 화면에 표시된 임시코드를 입력하세요.

## 실행 중 문제가 생기면

| 증상 | 확인할 사항 |
|---|---|
| `FileAlreadyExistsException: seat.txt` | 자동 시연이 기존 좌석 파일을 보호하기 위해 멈춘 경우입니다. 빈 폴더에서 JAR의 절대 경로를 지정해 실행하세요. |
| 한글이 깨짐 | 소스는 UTF-8로 열고, Windows 터미널에서 `chcp 65001`을 실행한 뒤 다시 시도하세요. |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | `$driver`가 실제 Connector/J 파일을 가리키는지 `Test-Path $driver`로 확인하세요. |
| `연결 실패!!` | MySQL 실행 상태와 `java` 데이터베이스 이름, 각 소스 파일의 접속 설정을 확인하세요. |

## 회원 ID와 좌석 번호가 저장되는 위치

프로그램은 실행한 폴더에 회원 ID를 `id.txt`로, 좌석 번호를 `seat.txt`로 저장합니다. 자동 시연은 로그인 단계를 건너뛰며 종료할 때 시연용 `seat.txt`를 지웁니다.

[회원 ID 예시](results/id.txt)와 [좌석 번호 예시](results/seat.txt)는 가상 회원으로 별도 테스트한 결과입니다. 예시 파일을 유지하려면 `docs/results/` 밖에서 실행하세요.
