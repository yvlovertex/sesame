package fr.sesame.caracteres;

public class Majuscules implements JeuDeCaracteres {
    @Override public String caracteres() {
        return "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    }
    @Override public String nom() {
        return "Majuscules";
    }
}
