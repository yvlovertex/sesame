package fr.sesame.generateur.caracteres;

public class Minuscules implements JeuDeCaracteres {
    @Override public String caracteres() {
        return "abcdefghijklmnopqrstuvwxyz";
    }
    @Override public String nom() {
        return "Minuscules";
    }
}
