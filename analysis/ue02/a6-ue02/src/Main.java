/**
 * L1=("a","1","b"," ","c","!","*","4")
 * L2=("a","1","b","2","c","2","d","4")
 * L3=("c","2"," ","3","f","5")
 * L4=("a","1","b","2","c","3","d","4")
 * L5=("a","1","b","2","a","3","d","4")
 * L6=("a","1","b","1"," ","2","d","4")
 *
 */

void main() {

    var l1 = take("a", "1", "b", " ", "c", "!", "*", "4");
    var l2 = take("a", "1", "b", "2", "c", "2", "d", "4");
    var l3 = take("c", "2", " ", "3", "f", "5");
    var l4 = take("a", "1", "b", "2", "c", "3", "d", "4");
    var l5 = take("a", "1", "b", "2", "a", "3", "d", "4");
    var l6 = take("a", "1", "b", "1", " ", "2", "d", "4");
    printResult(l1);
    printResult(l2);
    printResult(l3);
    printResult(l4);
    printResult(l5);
    printResult(l6);
}


public static void printResult(List<String> list) {
    System.out.println("Given " + list);
    var X = definitionsMenge(list);
    var Y = bildMenge(list);
    System.out.println("X of List " + X + " " + X.size() + " Elements in Total");
    System.out.println("Y of List " + Y + " " + Y.size() + " Elements in Total");
    System.out.println(werteTabelle(list));
    System.out.println("Is it a function: " + isFunction(list));
    System.out.println("Is Injective: " + isInjective(list));
    System.out.println("Is Surjective: " + isSurjective(list));
    System.out.println("Is Bijective: " + isBijective(list));
    System.out.println("===========================================");
}

public static List<String> take(String... values) {
    if (values.length % 2 != 0) {
        throw new IllegalArgumentException("The list has to contain even number of elements");
    }

    return Arrays.stream(values).toList();
}

public static List<String> definitionsMenge(List<String> l) {
    var result = new ArrayList<String>();
    for (int i = 0; i < l.size(); i += 2) {
        result.add(l.get(i));
    }
    return result.stream().distinct().toList();
}

public static List<String> bildMenge(List<String> l) {
    var result = new ArrayList<String>();
    for (int i = 1; i < l.size(); i += 2) {
        result.add(l.get(i));
    }
    return result.stream().distinct().toList();
}

public static Map<String, List<String>> werteTabelle(List<String> l) {
    Map<String, List<String>> m = new HashMap<>();
    for (int i = 0; i < l.size() - 1; i += 2) {
        var v = l.get(i);
        var k = l.get(i + 1);
        if (m.containsKey(k)) {
            m.get(k).add(v);
        } else {
            m.put(k, new ArrayList<>(List.of(v)));
        }
    }
    return m;
}

public static boolean isFunction(List<String> l) {
    return !definitionsMenge(l).contains(" ");

}

public static boolean isInjective(List<String> list) {
    var values = werteTabelle(list).values();
    return values.stream().allMatch(l -> l.size() <= 1) &&
            values.stream().distinct().toList().size() == values.size() &&
            isFunction(list);
}

public static boolean isSurjective(List<String> list) {
    var values = werteTabelle(list).values();
    return values.stream().noneMatch(List::isEmpty) && isFunction(list);
}

public static boolean isBijective(List<String> list) {
    return isInjective(list) && isSurjective(list);
}
