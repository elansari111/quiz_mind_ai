package com.quizmindai.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OpenAiService {

    private static final Logger log = LoggerFactory.getLogger(OpenAiService.class);
    private final ChatClient chatClient;

    public OpenAiService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String generateQuizQuestion(String topic, String difficulty, String questionType) {
        String prompt = String.format(
            "Generate a %s %s question about %s. " +
            "Provide the question and 4 possible answers with the correct answer marked. " +
            "Format: Question: [question text]\\n" +
            "A) [option 1]\\n" +
            "B) [option 2]\\n" +
            "C) [option 3]\\n" +
            "D) [option 4]\\n" +
            "Correct: [A/B/C/D]",
            difficulty, questionType, topic
        );

        try {
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Error generating quiz question", e);
            return "Error generating question. Please try again.";
        }
    }

    public String evaluateAnswer(String question, String userAnswer, String correctAnswer) {
        String prompt = String.format(
            "Question: %s\\n" +
            "User's answer: %s\\n" +
            "Correct answer: %s\\n" +
            "Evaluate the user's answer and provide feedback. " +
            "Be encouraging but accurate. If the answer is wrong, explain why.",
            question, userAnswer, correctAnswer
        );

        try {
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Error evaluating answer", e);
            return "Error evaluating answer. Please try again.";
        }
    }

    public String generateQuizExplanation(String quizTopic, List<String> questions) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate a comprehensive explanation for a quiz about ").append(quizTopic).append(".\\n\\n");
        prompt.append("Questions covered:\\n");
        for (int i = 0; i < questions.size(); i++) {
            prompt.append(i + 1).append(". ").append(questions.get(i)).append("\\n");
        }
        prompt.append("\\nProvide educational content that helps students understand these topics better.");

        try {
            return chatClient.prompt()
                    .user(prompt.toString())
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Error generating quiz explanation", e);
            return "Error generating explanation. Please try again.";
        }
    }

    public String suggestImprovements(String quizTitle, String quizContent) {
        String prompt = String.format(
            "Review this quiz and suggest improvements:\\n" +
            "Title: %s\\n" +
            "Content: %s\\n\\n" +
            "Provide suggestions for better questions, clearer wording, and improved educational value.",
            quizTitle, quizContent
        );

        try {
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Error generating improvement suggestions", e);
            return "Error generating suggestions. Please try again.";
        }
    }
}
