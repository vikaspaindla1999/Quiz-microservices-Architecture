package com.example.QuizService.service;

import com.example.QuizService.feign.QuizInterface;
import com.example.QuizService.model.QuestionWrapper;
import com.example.QuizService.model.Quiz;
import com.example.QuizService.model.Response;
import com.example.QuizService.repo.QuizRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizService {

    @Autowired
   private QuizRepo quizRepo;

    @Autowired
    private QuizInterface quizInterface;


    public ResponseEntity<String> createQuiz(String category, Integer numQ, String title) {

        Quiz quiz = new Quiz();
        List<Integer> questions=quizInterface.getQuestionsForQuiz(category,numQ).getBody();
        quiz.setTitle(title);
        quiz.setQuestionIds(questions);
        quizRepo.save(quiz);
        return new ResponseEntity<>("success", HttpStatus.CREATED);
    }

    public ResponseEntity<List<QuestionWrapper>> getQuiz(Integer id) {

           Quiz quiz= quizRepo.findById(id).orElse(new Quiz());
           List<Integer> questionIds=quiz.getQuestionIds();
           List<QuestionWrapper> questions=quizInterface.getQuestionsById(questionIds).getBody();

        return new ResponseEntity<>(questions,HttpStatus.OK);
    }

    public ResponseEntity<Integer> getScore(Integer id, List<Response> response) {
         Integer score=quizInterface.getScore(response).getBody();
         return new ResponseEntity<>(score,HttpStatus.OK);

    }
}
