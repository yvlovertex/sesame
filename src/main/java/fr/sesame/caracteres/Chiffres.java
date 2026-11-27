package fr.sesame.caracteres;

public class Chiffres implements JeuDeCaracteres {
    @Override public String caracteres() {
        return "0123456789";
    }
    @Override public String nom() {
        return "Chiffres";
    }
}
