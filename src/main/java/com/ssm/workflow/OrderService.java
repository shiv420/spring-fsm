package com.ssm.workflow;

import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.StateMachineEventResult;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

@Service
public class OrderService {

    private final StateMachineFactory<
            OrderStates, OrderEvents> factory;


    public OrderService(
            StateMachineFactory<
                    OrderStates, OrderEvents> factory) {

        this.factory = factory;
    }

    public Mono<OrderEventResponse> createOrder(
            OrderRequestDTO orderRequest,
            String orderId) {

        Message<OrderEvents> message =
                MessageBuilder
                        .withPayload(OrderEvents.CREATE)
                        .setHeader("orderId", orderId)
                        .setHeader("price", orderRequest.amount())
                        .setHeader("customer",
                                orderRequest.customerName())
                        .build();

        StateMachine<OrderStates, OrderEvents> stateMachine =
                factory.getStateMachine(orderId);

        return stateMachine
                .startReactively()
                .then(
                        stateMachine.sendEventCollect(
                                Mono.just(message)))
                .map(results -> {
                    boolean accepted = results.stream()
                            .anyMatch(result ->
                                    result.getResultType()
                                            == StateMachineEventResult
                                            .ResultType.ACCEPTED);

                    return new OrderEventResponse(
                            orderId,
                            stateMachine.getState().getId(),
                            accepted);
                });
    }

    public record OrderEventResponse(
            String orderId,
            OrderStates state,
            boolean accepted) {
    }
}