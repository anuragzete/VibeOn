package com.project.vibeon.serviceimpl;

import com.project.vibeon.service.GenericOllamaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class GenericOllamaServiceImpl implements GenericOllamaService {
    private static Logger logger= LoggerFactory.getLogger(GenericOllamaServiceImpl.class);
     private ChatClient chatClient;
     private final ObjectMapper objectMapper;


     public GenericOllamaServiceImpl(ChatClient.Builder builder,ObjectMapper objectMapper){
          this.chatClient=builder.build();
          this.objectMapper=objectMapper;
     }

    @Override
    public <T> T generateContent(String prompt, Class<T> responseType) {
        if(prompt==null || prompt.trim().isEmpty()){
            throw new IllegalArgumentException("Prompt can not be null and empty");
        }
        try{
               String response=chatClient.prompt().user(prompt).call().content();
            return parseResponse(response,responseType);
        }catch (Exception e){
            logger.error(e.getMessage());
            throw new RuntimeException("Ollama api error");

        }
    }

    private <T> T parseResponse(String response, Class<T> responseType) {
        if(response==null ||response.trim().isEmpty()){
            throw new IllegalArgumentException("response can not be null and empty");

        }
        try{
          if(responseType.equals(String.class)){
              return responseType.cast(response);
          }
          String json=response.trim();
          if(json.startsWith("```json"))json=json.substring(7);
          else if(json.startsWith("```"))json=json.substring(3);
          if(json.endsWith("```"))json=json.substring(0,json.length()-3);
           return objectMapper.readValue(json.trim(),responseType);


        }catch (Exception e){
            logger.error("failed to parseResponse"+e.getMessage());
            throw new RuntimeException("failed to parse ollama response ");
        }
    }
}
