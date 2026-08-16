package com.ssm.workflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.action.Action;
import org.springframework.statemachine.config.EnableStateMachine;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.listener.StateMachineListener;



@Configuration
@EnableStateMachine
public class OrderSateMachineWorkFlow extends EnumStateMachineConfigurerAdapter<OrderStates ,OrderEvents> {

    private final Logger logger = LoggerFactory.getLogger(OrderSateMachineWorkFlow.class);
    @Override
    public void configure(StateMachineTransitionConfigurer<OrderStates, OrderEvents> transitions) throws Exception {
        transitions
                .withExternal()
                .source(OrderStates.CREATE_ORDER)
                .target(OrderStates.FULL_FILL)
                .event(OrderEvents.CREATE)
                //.action(createAndverifyInventory())
                .and()
                .withExternal()
                .source(OrderStates.FULL_FILL)
                .target(OrderStates.SHIPPED)
                .event(OrderEvents.SHIPMENT)
                .and()
                .withExternal()
                .source(OrderStates.SHIPPED)
                .target(OrderStates.DELIVERED)
                .event(OrderEvents.DELIVERY)
                .and()
                .withExternal()
                .source(OrderStates.DELIVERED)
                .target(OrderStates.NOTIFY)
                .event(OrderEvents.NOTIFY);

    }



    @Bean
    public Action<OrderStates, OrderEvents> createAndverifyInventory() {
        return ctx -> {
            logger.info("Creating Order ");
            logger.info("Verifying Inventory checked");
            logger.info(ctx.getStateMachine().getState().toString());
           // context.getStateMachine().sendEvent(OrderEvents.SHIPMENT);
            //context.getStateMachine().sendEvent(OrderEvents.PAYMENTS);
        };

    }

    @Override
    public void configure(StateMachineStateConfigurer<OrderStates, OrderEvents> states) throws Exception {
        states
                .withStates()
                .initial(OrderStates.CREATE_ORDER)
                .stateEntry(OrderStates.FULL_FILL,createAndverifyInventory())
                .state(OrderStates.SHIPPED)
                .state(OrderStates.DELIVERED)
                .end(OrderStates.NOTIFY);
    }


    @Override
    public void configure(StateMachineConfigurationConfigurer<OrderStates, OrderEvents> config)
            throws Exception {
        config
                .withConfiguration()
                .autoStartup(true)
                .listener(listener())   ;
    }

    @Bean
    public StateMachineListener<OrderStates, OrderEvents> listener() {
        return new OrderStatesListener();
    }







}
