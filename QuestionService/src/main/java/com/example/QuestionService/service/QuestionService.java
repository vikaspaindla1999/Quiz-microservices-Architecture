package com.example.QuestionService.service;

import com.example.QuestionService.model.Question;
import com.example.QuestionService.model.QuestionWrapper;
import com.example.QuestionService.model.Response;
import com.example.QuestionService.repo.QuestionRepo;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuestionService {
  @Autowired
    private QuestionRepo questionRepo;
    public ResponseEntity<List<Question>> getQuestions(){
      try{
      return new ResponseEntity<>(questionRepo.findAll(),HttpStatus.OK);}
      catch (Exception e){
              e.printStackTrace();
      }
      return new ResponseEntity<>(new ArrayList<>(),HttpStatus.BAD_REQUEST);
    }

  public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {
      try {
        return new ResponseEntity<>(questionRepo.findByCategoryIgnoreCase(category), HttpStatus.OK);
      }
      catch (Exception e){
        e.printStackTrace();
      }
      return new ResponseEntity<>(new ArrayList<>(),HttpStatus.BAD_REQUEST);
  }

  public ResponseEntity<String> addQuestion(Question question) {
      questionRepo.save(question);
      return new ResponseEntity<>("success",HttpStatus.CREATED);
  }

    public ResponseEntity<List<Integer>> getQuestionsForQuiz(String category, Integer numQ) {
        List<Integer> questions=questionRepo.findRandomQuestionsByCategory(category,numQ);
        return new ResponseEntity<>(questions,HttpStatus.OK);
    }

    public ResponseEntity<List<QuestionWrapper>> getQuestionsById(List<Integer> qIds) {
        List<QuestionWrapper> wrappers=new ArrayList<>();
        for(Integer id:qIds){
            Question question=questionRepo.findById(id).orElse(new Question());
            QuestionWrapper wrapper=new QuestionWrapper(question.getId(),question.getQuestionTitle(),question.getOption1(),question.getOption2(),question.getOption3(),question.getOption4());
            wrappers.add(wrapper);
        }

        return new ResponseEntity<>(wrappers,HttpStatus.OK);
    }

    public ResponseEntity<Integer> getScore(List<Response> responses) {
        Integer score=0;

        for (Response response:responses){
          Question question=questionRepo.findById(response.getId()).get();
          if (question.getRightAnswer().equalsIgnoreCase(response.getUserResponse()))
              score++;
        }
        return new ResponseEntity<>(score,HttpStatus.OK);
    }
}
