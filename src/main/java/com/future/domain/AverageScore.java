package com.future.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDate;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Accessors(chain = true)
public class AverageScore {
    private LocalDate date;
    private int score;
}
