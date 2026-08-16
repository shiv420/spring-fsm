package com.ssm.workflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;
import org.springframework.statemachine.state.State;



public class OrderStatesListener extends StateMachineListenerAdapter<OrderStates, OrderEvents> {

    private final Logger logger = LoggerFactory.getLogger(OrderStatesListener.class);

    @Override
    public void stateChanged(State<OrderStates, OrderEvents> from,
                             State<OrderStates, OrderEvents> to) {

        String fromState = (from == null) ? "NONE" : from.getId().name();

        logger.info("--------------------------------");
        logger.info("State Changed");
        logger.info("From : {}" , fromState);
        logger.info("To   : {}" , to.getId());
        logger.info("--------------------------------");
    }

    @Override
    public void eventNotAccepted(Message<OrderEvents> event) {
        System.out.println("Event Not Accepted : "
                + event.getPayload());
    }

}
