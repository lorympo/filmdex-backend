package lorenzomariapiscolla.filmdex.tools;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.Unirest;
import lorenzomariapiscolla.filmdex.entities.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MailgunSender {

    private final String domain;
    private final String apiKey;
    private final String sender;

    public MailgunSender(
            @Value("${mailgun.domain}") String domain,
            @Value("${mailgun.apiKey}") String apiKey,
            @Value("${mailgun.sender}") String sender
    ) {
        this.domain = domain;
        this.apiKey = apiKey;
        this.sender = sender;
    }

    public void sendRegistrationEmail(User recipient) {
        String subject = "Benvenuto su FilmDex!";
        String text = "Ciao " + recipient.getFirstName() + ", grazie per esserti registrato su FilmDex!";
        sendEmail(recipient.getEmail(), subject, text);
    }

    public void sendPasswordChangedEmail(User recipient) {
        String subject = "Password aggiornata su FilmDex";
        String text = "Ciao " + recipient.getFirstName() + ", la tua password su FilmDex è stata modificata con successo.";
        sendEmail(recipient.getEmail(), subject, text);
    }

    private void sendEmail(String to, String subject, String text) {
        // try-catch non bloccante cosi eventuali limiti sandbox Mailgun non fanno fallire registrazione o cambio password
        try {
            HttpResponse<JsonNode> response = Unirest.post("https://api.mailgun.net/v3/" + domain + "/messages")
                    .basicAuth("api", apiKey)
                    .field("from", sender)
                    .field("to", to)
                    .field("subject", subject)
                    .field("text", text)
                    .asJson();

            if (!response.isSuccess()) {
                System.out.println("Invio email Mailgun non riuscito (HTTP " + response.getStatus() + ")");
            }
        } catch (Exception ex) {
            System.out.println("Errore durante l'invio email tramite Mailgun: " + ex.getMessage());
        }
    }
}