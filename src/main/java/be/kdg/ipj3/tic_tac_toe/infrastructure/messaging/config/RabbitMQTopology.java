package be.kdg.ipj3.tic_tac_toe.infrastructure.messaging.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {

    public static final String GAME_EVENTS_EXCHANGE = "game-events";

    public static final String ACHIEVEMENT_QUEUE = "tictactoe.achievement-unlocked";
    public static final String ACHIEVEMENT_ROUTING_KEY = "tictactoe.achievement.unlocked";

    @Bean
    TopicExchange gameEventsExchange() {
        return new TopicExchange(GAME_EVENTS_EXCHANGE);
    }

    @Bean
    Queue achievementQueue() {
        return new Queue(ACHIEVEMENT_QUEUE, true);
    }

    @Bean
    Binding achievementBinding(Queue achievementQueue, TopicExchange gameEventsExchange) {
        return BindingBuilder
                .bind(achievementQueue)
                .to(gameEventsExchange)
                .with(ACHIEVEMENT_ROUTING_KEY);
    }
}
