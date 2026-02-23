package br.com.casi.dtos.importacao;

public record ImportResultDTO(String dataset,int processed,int inserted,int updated,int skipped) {}
