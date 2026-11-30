package com.mycompany.mavenproject1.model;

import java.sql.Timestamp;

/**
 * Entidade Conquista (Achievement).
 * Atende ao Requisito Bônus de Sistema de Achievements do IFMS.
 */
public class Conquista {

    private int id;
    private String chave;
    private String nome;
    private String descricao;
    private String icone;
    private int recompensaMoedas;
    private boolean desbloqueada;
    private Timestamp dataDesbloqueio;

    public Conquista() {
    }

    public Conquista(int id, String chave, String nome, String descricao, String icone, int recompensaMoedas, boolean desbloqueada, Timestamp dataDesbloqueio) {
        this.id = id;
        this.chave = chave;
        this.nome = nome;
        this.descricao = descricao;
        this.icone = icone;
        this.recompensaMoedas = recompensaMoedas;
        this.desbloqueada = desbloqueada;
        this.dataDesbloqueio = dataDesbloqueio;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getChave() {
        return chave;
    }

    public void setChave(String chave) {
        this.chave = chave;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getIcone() {
        return icone;
    }

    public void setIcone(String icone) {
        this.icone = icone;
    }

    public int getRecompensaMoedas() {
        return recompensaMoedas;
    }

    public void setRecompensaMoedas(int recompensaMoedas) {
        this.recompensaMoedas = recompensaMoedas;
    }

    public boolean isDesbloqueada() {
        return desbloqueada;
    }

    public void setDesbloqueada(boolean desbloqueada) {
        this.desbloqueada = desbloqueada;
    }

    public Timestamp getDataDesbloqueio() {
        return dataDesbloqueio;
    }

    public void setDataDesbloqueio(Timestamp dataDesbloqueio) {
        this.dataDesbloqueio = dataDesbloqueio;
    }

    public String getStatusVisual() {
        return desbloqueada ? "✅ Conquistada" : "🔒 Bloqueada";
    }
}
