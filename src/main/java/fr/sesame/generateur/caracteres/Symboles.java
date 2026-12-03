package fr.sesame.caracteres;

public class Symboles implements JeuDeCaracteres {
    @Override public String caracteres() {
        return "!@#$%^&*()-_=+[]{}";
    }
    @Override public String nom() {
        return "Symboles";
    }
}
