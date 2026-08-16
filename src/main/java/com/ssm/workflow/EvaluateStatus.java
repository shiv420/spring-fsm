package com.ssm.workflow;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.guard.Guard;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@Qualifier("evaluateStatus")
public class EvaluateStatus implements Guard<OrderStates, OrderEvents> {

    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(EvaluateStatus.class);

    @Override
    public boolean evaluate(StateContext<OrderStates, OrderEvents> context) {
        logger.info("Evaluating status for order");
       var headers = context.getMessage().getHeaders();
       return Objects.nonNull(headers.get("customer"));

    }
}
