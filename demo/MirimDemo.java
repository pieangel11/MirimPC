import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

/** Run only the local seat, rate and payment steps of MirimPC. */
public final class MirimDemo {
    private static final PrintStream screen = System.out;
    private static final class Finished extends RuntimeException {}
    private static final class DemoPayment extends Payment {
        @Override public void setcountdown() {
            // Stop before the busy wait, menu restart and System.exit.
            throw new Finished();
        }
    }

    private static void input(String values) {
        System.setIn(new ByteArrayInputStream(values.getBytes(StandardCharsets.US_ASCII)));
    }

    private static int rate(int choice) {
        input(choice + "\n");
        return new Part_Time().ChooseParttime();
    }

    private static String checkout(int price, String keys) throws Exception {
        input(keys);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(bytes, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            new DemoPayment().setPayment(price);
            throw new AssertionError("Missing payment confirmation");
        } catch (Finished confirmed) {
            return bytes.toString(StandardCharsets.UTF_8);
        } finally {
            System.setOut(screen);
        }
    }

    private static void verify(boolean ok, String step) {
        if (!ok) throw new AssertionError(step);
    }

    private static void tests() throws Exception {
        int[] won = {1000, 2000, 3000, 5000, 10000};
        try (PrintStream quiet = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(quiet);
            for (int i = 0; i < won.length; i++)
                verify(rate(i + 1) == won[i], "rate " + (i + 1));
        } finally {
            System.setOut(screen);
        }
        verify(checkout(3000, "1 1").contains("결제 금액 3000원"), "card");
        verify(checkout(3000, "2 1 3000").contains("거스름돈은 0원"), "exact cash");
        verify(checkout(3000, "2 1 5000").contains("거스름돈은 2000원"), "change");
        String retry = checkout(3000, "2 1 2000 1 5000");
        verify(retry.contains("잔액이 부족합니다") && retry.contains("거스름돈은 2000원"), "retry");
        screen.println("PASS | 5 rates, card, exact cash, change, insufficient cash + retry");
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("--test")) {
            tests();
            return;
        }
        Path seat = Path.of("seat.txt");
        // Seat.seat() always writes this relative path. Never replace existing data.
        Files.createFile(seat);
        try {
            screen.println("MirimPC | DB 없이 실행하는 예시 · 17번 → 3번 요금제 → 현금 5,000원");
            input("17\n");
            new Seat().seat();
            String selected = Files.readString(seat).trim();
            verify("17".equals(selected), "seat.txt");
            screen.println(selected);
            int price = rate(3);
            verify(price == 3000, "3:20 plan");
            screen.println("3");
            String receipt = checkout(price, "2 1 5000");
            verify(receipt.contains("거스름돈은 2000원"), "change");
            screen.print(receipt.replace("번호입력 : ", "번호입력 : 2\n")
                    .replace("번호를 입력하세요 : ", "번호를 입력하세요 : 1")
                    .replace("투입금액을 입력하세요 : ", "투입금액을 입력하세요 : 5000"));
            screen.println("[시연 종료] 카운트다운과 첫 화면 복귀는 생략합니다.");
        } finally {
            Files.deleteIfExists(seat);
        }
    }
}
