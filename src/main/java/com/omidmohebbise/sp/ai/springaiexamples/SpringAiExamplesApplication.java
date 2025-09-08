package com.omidmohebbise.sp.ai.springaiexamples;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omidmohebbise.sp.ai.springaiexamples.model.Animal;
import com.omidmohebbise.sp.ai.springaiexamples.model.Person;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@SpringBootApplication
public class SpringAiExamplesApplication {


    public SpringAiExamplesApplication(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public static void main(String[] args) {
        SpringApplication.run(SpringAiExamplesApplication.class, args);
    }

    private final ChatClient chatClient;

    @GetMapping("/generate/{type}/{count}")
    public Object generate(
            @PathVariable String type, @PathVariable int count) {
        // Guardrails for the LLM: demand strict JSON array matching our schema.
        String baseInstruction = """
                You are a JSON data generator.
                Return ONLY a JSON array, no prose, no code fences.
                Array length: %d.
                The schema depends on the requested type:
                
                - persons: [{"name": string, "age": number, "country": string}]
                - animals: [{"commonName": string, "scientificName": string, "habitat": string}]
                
                Rules:
                - Do not include extra fields.
                - Prefer realistic, diverse values.
                - If unsure, use null for that field.
                """.formatted(count);

        try {
            return switch (type.toLowerCase()) {
                case "persons", "people", "person" -> {
                    String prompt = baseInstruction + "\nGenerate: persons";
                    String json = chatClient.prompt()
                            .system("Follow the user instruction exactly.")
                            .user(prompt)
                            .call()
                            .content();
                    List<Person> persons = new ObjectMapper()
                            .readValue(json, new TypeReference<List<Person>>() {
                            });


                    yield persons;
                }
                case "animals", "animal" -> {
                    String prompt = baseInstruction + "\nGenerate: animals";
                    var json = chatClient.prompt()
                            .system("Follow the user instruction exactly.")
                            .user(prompt)
                            .call()
                            .content();
                    List<Animal> animals = new ObjectMapper()
                            .readValue(json, new TypeReference<List<Animal>>() {
                            });
                    yield animals;
                }
                default -> throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unknown type: " + type + " (use 'persons' or 'animals')"
                );
            };
        } catch (Exception ex) {
            // If the model returned non-JSON or wrong shape, surface a clear error.
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Failed to parse AI response into a list of " + type + ": " + ex.getMessage(), ex
            );
        }
    }
}
