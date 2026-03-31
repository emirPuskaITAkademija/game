package com.academy.game.player;

public class PlayerDto {

    private String ime;
    private int bodovi;

    public PlayerDto() {
    }

    public PlayerDto(String ime, int bodovi) {
        this.ime = ime;
        this.bodovi = bodovi;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public int getBodovi() {
        return bodovi;
    }

    public void setBodovi(int bodovi) {
        this.bodovi = bodovi;
    }
}