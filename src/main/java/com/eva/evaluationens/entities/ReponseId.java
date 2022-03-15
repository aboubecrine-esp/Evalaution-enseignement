package com.eva.evaluationens.entities;

import java.io.Serializable;

public class ReponseId implements Serializable {

    private Long idQuestion;
    private Long matriculEt;
    private String codeEm;

    public ReponseId(){
    }

    public ReponseId(Long idQuestion, Long matriculEt, String codeEm) {
        this.idQuestion = idQuestion;
        this.matriculEt = matriculEt;
        this.codeEm = codeEm;
    }
}
