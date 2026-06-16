package com.avengers.command.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class DiceService {

    public int roll(int sides) {
        if (sides < 1) sides = 1;
        return ThreadLocalRandom.current().nextInt(1, sides + 1);
    }
}
