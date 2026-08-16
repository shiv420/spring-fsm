package com.ssm.workflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.action.Action;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.guard.Guard;
import org.springframework.statemachine.listener.StateMachineListener;

import java.util.EnumSet;

@Configuration
@EnableStateMachineFactory
public class OrderSateMachineWorkFlow extends EnumStateMachineConfigurerAdapter<OrderStates ,OrderEvents> {

    private final Logger logger = LoggerFactory.getLogger(OrderSateMachineWorkFlow.class);

    private final @Qualifier("evaluateStatus") Guard<OrderStates, OrderEvents> evaluateStatus;

    public OrderSateMachineWorkFlow(Guard<OrderStates, OrderEvents> evaluateStatus) {
        this.evaluateStatus = evaluateStatus;

    }
    @Override
    public void configure(StateMachineTransitionConfigurer<OrderStates, OrderEvents> transitions) throws Exception {
        transitions
                .withExternal()
                .source(OrderStates.CREATE_ORDER)
                .target(OrderStates.CREATE_CHECK)
                .event(OrderEvents.CREATE)
                .and()
                .withChoice()
                .source(OrderStates.CREATE_CHECK)
                .first(
                        OrderStates.FULL_FILL,
                        evaluateStatus,
                        createAndVerifyInventory())
                .last(OrderStates.CANCELLED)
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
    @Override
    public void configure(
            StateMachineStateConfigurer<
                    OrderStates, OrderEvents> states)
            throws Exception {
        states
                .withStates()
                .initial(OrderStates.CREATE_ORDER)
                .choice(OrderStates.CREATE_CHECK)
                .states(EnumSet.allOf(OrderStates.class));
    }


    @Bean
    public Action<OrderStates, OrderEvents> createAndVerifyInventory() {
        return ctx -> {
            logger.info(String.valueOf(ctx.getExtendedState().toString()));
            logger.info("Creating Order ");
            logger.info("Verifying Inventory checked");

            logger.info(ctx.getMessage().getHeaders().toString());
            ctx.getExtendedState().getVariables().put("inventory", "positive");
        };

    }

    @Override
    public void configure(StateMachineConfigurationConfigurer<OrderStates, OrderEvents> config)
            throws Exception {
        config
                .withConfiguration()
                .autoStartup(false)
                .listener(listener());
    }

    @Bean
    public StateMachineListener<OrderStates, OrderEvents> listener() {
        return new OrderStatesListener();
    }

}
