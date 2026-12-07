package com.rv.stockalerts.evaluation.chain;

import com.rv.stockalerts.evaluation.condition.ConditionStrategyFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EvaluationChainConfig {

    /**
     * valid price → rule active → condition met
     */
    @Bean
    public EvaluationCheck evaluationChain(ConditionStrategyFactory strategyFactory) {
        EvaluationCheck first = new ValidPriceCheck();
        first.linkWith(new RuleActiveCheck())
                .linkWith(new ConditionMetCheck(strategyFactory));
        return first;
    }
}
