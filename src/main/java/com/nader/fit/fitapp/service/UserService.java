package com.nader.fit.fitapp.service;

import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;

@Service
public class UserService {

    public long getUptimeSeconds() {
        long ms = ManagementFactory.getRuntimeMXBean().getUptime();
        return ms / 1000;
    }
}