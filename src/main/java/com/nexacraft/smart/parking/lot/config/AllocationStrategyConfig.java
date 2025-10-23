package com.nexacraft.smart.parking.lot.config;

import com.nexacraft.smart.parking.lot.stategy.allocation.AllocationStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

public class AllocationStrategyConfig {

    @Value("${allocation.strategy}")
    private String strategyName;

    @Autowired
    ApplicationContext applicationContext;

    @Bean
    public AllocationStrategy allocation(){
       return applicationContext.getBean(strategyName,AllocationStrategy.class);
    }

}
