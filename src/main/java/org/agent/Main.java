package org.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    record Message(String role,String content){}
    static final String URL = "http://127.0.0.1:8081/v1/chat/completions";
    static final String MODEL = "mlx-community/Qwen3-4B-4bit";
    static final HttpClient HTTP = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();
    static final ObjectMapper JSON = new ObjectMapper();

    static String ask(List<Message> messages) throws Exception{
        String body=JSON.writeValueAsString(Map.of("model",MODEL,"messages",messages,"max_tokens",1000));
        HttpRequest request= HttpRequest.newBuilder(URI.create(URL)).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();

        HttpResponse<String> response= HTTP.send(request,HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() !=200){
            throw new IllegalStateException("模型返回错误："+response.body());
        }

        JsonNode root =JSON.readTree(response.body());

        return root.path("choices").path(0).path("message").path("content").asText();
    }
    static void main() throws Exception{
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
//        IO.println(String.format("Hello and welcome!"));
//
//        for (int i = 1; i <= 5; i++) {
//            //TIP Press <shortcut actionId="Debug"/> to start debugging your code. We have set one <icon src="AllIcons.Debugger.Db_set_breakpoint"/> breakpoint
//            // for you, but you can always add more by pressing <shortcut actionId="ToggleLineBreakpoint"/>.
//            IO.println("i = " + i);
//        }

        List<Message> messages=List.of(new Message("user","请用一句话介绍你自己"));
//        String asked = ask(messages);

//        String  result="AI".concat(":"+asked);
        System.out.println("AI:" + ask(messages));
    }
}
