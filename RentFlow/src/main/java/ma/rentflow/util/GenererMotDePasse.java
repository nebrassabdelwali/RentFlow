package ma.rentflow.util;

public class GenererMotDePasse {

    public static void main(String[] args) {

        String hash = MotDePasseUtil.hasher("0000");

        System.out.println(hash);
    }
}