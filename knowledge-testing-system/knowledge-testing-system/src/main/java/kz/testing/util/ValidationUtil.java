package kz.testing.util;
public final class ValidationUtil {
    private ValidationUtil(){}
    public static boolean isBlank(String v){return v==null || v.trim().isEmpty();}
    public static void requireText(String v, String name){ if(isBlank(v)) throw new IllegalArgumentException(name+" бос болмауы керек"); }
    public static void requirePositive(int v, String name){ if(v<=0) throw new IllegalArgumentException(name+" 0-ден үлкен болуы керек"); }
}
