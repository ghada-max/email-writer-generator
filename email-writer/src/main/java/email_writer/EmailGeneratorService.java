package email_writer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Service
public class EmailGeneratorService {

   private final WebClient webclient;

    @Value("${gemini.api.url}")
    private String geminiUrl;

    @Value(("${gemini.api.key}"))
    private String geminiApiKey;

    public EmailGeneratorService(WebClient webclient) {
        this.webclient = webclient;
    }


    public String generateEmailReply(EmailRequest emailRequest){

        String prompt=buildPrompt(emailRequest);
        Map<String, Object> requestBody= Map.of(

                "contents", new Object[]{

                        Map.of("parts", new Object[]{

                                Map.of("text", prompt)
                        })
                }
        );
//return response
        String response = webclient.post()
                .uri(geminiUrl + geminiApiKey)
                .header("Content-type","application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();


        return extractResponseContent(response);

    }


    private String extractResponseContent(String response){
        try{
             ObjectMapper mapper=new ObjectMapper();
             JsonNode rootNode = mapper.readTree(response);
             return rootNode.path("candidates")
                     .get(0)
                     .path("content")
                     .path("parts")
                     .get(0)
                     .path("text")
                     .asText();



        }catch (Exception e){

            return "Error processing request: "+e.getMessage();

        }
    }



    private String buildPrompt(EmailRequest emailRequest){
        StringBuilder prompt=new StringBuilder();
        prompt.append("generate a proffesional email reply for the following email please dont generatr a subject line");
        if(emailRequest.getTone() !=null && !emailRequest.getTone().isEmpty()){

            prompt.append("Use a ").append(emailRequest.getTone()).append(" tone");
        }
        prompt.append("\n Original email: \n").append(emailRequest.getEmailContent());
        return  prompt.toString();

    }
}


