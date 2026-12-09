package fr.vince.miam.api.exception;

public class CodeInvitationInvalideException extends RuntimeException {

    public CodeInvitationInvalideException() {
        super("Ce code d'invitation est invalide ou a expiré.");
    }

}
