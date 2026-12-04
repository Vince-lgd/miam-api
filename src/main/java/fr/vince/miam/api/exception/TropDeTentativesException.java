package fr.vince.miam.api.exception;

public class TropDeTentativesException extends RuntimeException {

    public TropDeTentativesException() {
        super("Trop de tentatives de connexion. Réessayez dans quelques minutes.");
    }
}