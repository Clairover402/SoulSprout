package com.future.domain.DTO;

import com.future.allUtils.enums.QuestionType;
import com.future.domain.entity.Question;
import com.future.domain.entity.Questionnaire;
import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import java.time.LocalDateTime;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionnaireDTO  {
    private Questionnaire questionnaire;
    private List<Question> questions;
}
