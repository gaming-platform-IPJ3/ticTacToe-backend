package be.kdg.ipj3.tic_tac_toe.infrastructure.messaging.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {
    // Exchange names
    public static final String GAME_EVENTS_EXCHANGE = "game-events";

    public static final String GAME_START_QUEUE = "platform.game-start";
    public static final String GAME_END_QUEUE = "platform.game-end";

    public static final String GAME_START_ROUTING = "game.start";
    public static final String GAME_END_ROUTING = "game.end";

    // Exchange
    @Bean
    TopicExchange gameEventsExchange() {
        return new TopicExchange(GAME_EVENTS_EXCHANGE);
    }

    // Queues
    @Bean
    Queue gameStartQueue() {
        return new Queue(GAME_START_QUEUE, true);
    }

    @Bean
    Queue gameEndQueue() {
        return new Queue(GAME_END_QUEUE, true);
    }

    // Bindings
    @Bean
    Binding gameStartBinding(
            Queue gameStartQueue,
            TopicExchange gameEventsExchange
    ) {
        return BindingBuilder
                .bind(gameStartQueue)
                .to(gameEventsExchange)
                .with(GAME_START_ROUTING);
    }

    @Bean
    Binding gameEndBinding(
            Queue gameEndQueue,
            TopicExchange gameEventsExchange
    ) {
        return BindingBuilder
                .bind(gameEndQueue)
                .to(gameEventsExchange)
                .with(GAME_END_ROUTING);
    }
}