//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

List<Double> cartToPolar(double reel, double imaginary) {

    System.out.println("===== Cart To Polar =====");
    System.out.printf("Given: %f + i * %f", reel, imaginary);
    var radius = Math.sqrt(reel * reel + imaginary * imaginary);
    var angle = Math.atan(imaginary / reel);
    if (reel < 0) angle += Math.PI;

    System.out.printf("%.4f * e^(i*%.4f) \n", radius, angle);
    System.out.println("===== End Of Cart To Polar  =====");
    System.out.println();
    return List.of(radius, angle);
}

List<Double> polarToCart(List<Double> l) {
    System.out.println("=====Polar to cart =====");
    System.out.printf("Given: %f * e^(i * %f) \n ", l.get(0), l.get(1));

    double a = l.get(0) * Math.cos(l.get(1));
    double b = l.get(0) * Math.sin(l.get(1));
    System.out.printf("%.4f + %.4f * i \n", a, b);
    System.out.println("===== END OF POLAR TO CART =====");
    System.out.println();
    return List.of(a, b);

}

void nth_root(double a, double b, int n) {
    System.out.println("====== NTH ROOT ======");
    var radius = Math.sqrt(a * a + b * b);
    var nRoot = Math.pow(radius, 1.0 / n);
    var phi = Math.atan2(b , a);
    System.out.printf("Given: %f + i * %f \n ", a, b);
    for (int k = 0; k < n ; k++) {
        System.out.println("===== Solution number ===== " + (k + 1));

        var angle = (phi + k * 2 * Math.PI) / n;
        var x = nRoot * Math.cos(angle);
        var y = nRoot * Math.sin(angle);

        System.out.println("kartesisch: " + x + " + i *" + y );
        System.out.println("Polar: " + radius + " * e^" +angle );
        System.out.println("===== End Of Solution number ===== " + (k + 1));
        System.out.println();
    }

}

void main() {
    //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
    // to see how IntelliJ IDEA suggests fixing it.
    var z1 = cartToPolar(1, 1);
    var z2 = cartToPolar(-1, 1);
    var z3 = cartToPolar(-1, -1);
    var z4 = cartToPolar(1, -1);
    polarToCart(z1);
    polarToCart(z2);
    polarToCart(z3);
    polarToCart(z4);
    nth_root(1, 0, 3);
}
