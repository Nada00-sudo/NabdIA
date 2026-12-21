package com.nabdia.users.dto;

import com.nabdia.users.entity.*;
import java.time.Instant;

public record Answer(String question, boolean answer, Instant recordedAt) {
    public Answer(Reponse r) { this(r.getQuestion(),r.isAnswer(),r.getRecordedAt()); }
}
