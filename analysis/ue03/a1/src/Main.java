//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
private void P() {
    System.out.println("=======================SECOND TASK========================");
    var nums = new ArrayList<Long>();
    var start = LocalTime.now();
    var end = start.plusMinutes(10);
    // Grundsaetlich brauche ich kein Start und Stop, aber es ist fuer mich leichter, wenn ich das Program programmatisch stoppe.
    for (long i = 1; i < Long.MAX_VALUE; i++) {
        double sum = 0;
        for (long j = 1; j <= i ; j++) {
            if (LocalTime.now().isAfter(end)) break;
            if (i % j != 0) continue;
            sum += j;
            if (sum / 2 == i) {
                System.out.println(i);
                nums.add(i);
                break;
            }

        }
        if (LocalTime.now().isAfter(end)) break;


    }
    System.out.println("Die folgende Zahlen sind vollkommen");
    System.out.println(nums);
    System.out.println("================================================");

}

private void calculatePi() {
    double smallerThan10toPowerOf0 = -1;
    double smallerThan10toPowerOfMinus3 = -1;
    double sum = 0;
    double sign = 1;

    System.out.println("WITH THE GIVEN METHOD SUBTASK a)");
    for (long i = 0; i <= Integer.MAX_VALUE; i++) {

        sum += sign / ((i << 1) | 1);
        var result = 4.0 * sum;
        var error = Math.abs(Math.PI - result);
        if (error < 1 && smallerThan10toPowerOf0 == -1) {
            System.out.println("VAlue of i = " + i + 1);
            System.out.printf("f(x) = %.20f \n", sum);
            System.out.printf("PI = %.20f \n", result);
            smallerThan10toPowerOf0 = i;

        }
        if (error < 1e-3 && smallerThan10toPowerOfMinus3 == -1) {
            System.out.println("VAlue of i = " + i + 1);

            System.out.printf("f(x) = %.20f \n", sum);
            System.out.printf("PI = %.20f \n", result);
            smallerThan10toPowerOfMinus3 = i;

        }

        if (error < 1e-6) {
            System.out.println("VAlue of i = " + i + 1);

            System.out.printf("f(x) = %.20f \n", sum);
            System.out.printf("PI = %.20f \n", result);
            break;
        }

        sign = -sign;
    }
}

void main() {
    //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
    // to see how IntelliJ IDEA suggests fixing it.
    calculatePi();
    System.out.println("======================");
    System.out.println("AFTER ARCHIMEDES");
    System.out.println("======================");

    for (int i = 0; i < Integer.MAX_VALUE; i++) {
        var result = calculatePIAfterArchimdes(i);
        var error = Math.PI - calculatePIAfterArchimdes(i);
        if (error < 1e-6) {
            System.out.println("VAlue of i = " + i + 1);

            System.out.printf("PI = %.20f \n", result);
            break;
        }
    }
    P();



}

public double calculatePIAfterArchimdes(int sides) {
    // Quelle: https://www.youtube.com/watch?v=DLZMZ-CT7YU&t=234s

    return Math.sin(Math.toRadians(180) / sides) * sides;
}
