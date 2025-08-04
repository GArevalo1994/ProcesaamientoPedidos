package com.rest.pedidos.ProcesamientoPedidos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.*;

import lombok.extern.slf4j.Slf4j;

import org.hibernate.type.format.jackson.JacksonJsonFormatMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.core.RabbitMessagingTemplate;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;


@Configuration
@Slf4j
public class RabbitMQConfig{

    @Value("${app.rabbitmq.orders-exchange-name}")
    private String ordersExchangeName;

    @Value("${app.rabbitmq.dlx-exchange-name}")
    private String dlxExchangeName;

    @Value("${app.rabbitmq.normal-orders-queue}")
    private String normalOrdersQueue;

    @Value("${app.rabbitmq.urgent-orders-queue}")
    private String urgentOrdersQueue;

    @Value("${app.rabbitmq.failed-payments-queue}")
    private String failedPaymentsQueue;

    @Value("${app.rabbitmq.dlq-queue-name}")
    private String dlqQueueName;

    
   @Bean
   public Jackson2JsonMessageConverter messageConverter(){
      return new Jackson2JsonMessageConverter();
   }

   @Bean
   public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,Jackson2JsonMessageConverter converter){
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
         // Setup for Publisher Confirms (ensures message reached the broker)
         template.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                System.out.println("Publisher Confirm: Message with CorrelationData '{}' delivered to broker."+correlationData);
            } else {
                System.out.println("Publisher Confirm Failed: Message with CorrelationData '{}' NOT delivered. Cause: {}"+correlationData+" "+cause);
                // Implement retry logic or error notification here
            }
        });
        return template;
   }
   @Bean
   public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter messageConverter) {
       SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
       factory.setConnectionFactory(connectionFactory);
       factory.setMessageConverter(messageConverter); // <--- Assign your converter here
 
       log.info("✔️ Configured SimpleRabbitListenerContainerFactory to receive JSON messages.");
       return factory;
   }

   @Bean
   public TopicExchange ordersExchange(){
    return new TopicExchange(ordersExchangeName, true, false);
   }

   @Bean
   public FanoutExchange dlxExchange(){
    return new FanoutExchange(dlxExchangeName, true, false);
   }

   @Bean
   public Queue normalOrdersQueue(){
         Queue queue = QueueBuilder.durable(normalOrdersQueue)
                    .withArgument("x-dead-letter-exchange", dlxExchangeName)
                    .build();
        return queue;
   }

   @Bean
   public Queue urgentOrdersQueue(){
       Queue queue = QueueBuilder.durable(urgentOrdersQueue)
                    .withArgument("x-dead-letter-exchange", dlxExchangeName)
                    .build();
        return queue;
   }

   @Bean
   public Queue failedPaymentQueue(){
        Queue queue = QueueBuilder.durable(failedPaymentsQueue)
                      .withArgument("x-dead-letter-exchange", dlxExchangeName)
                      .build();
        return queue;
   }
   
   @Bean
   public Queue dlqQueue(){
        Queue queue =  QueueBuilder.durable(dlqQueueName).build();
        return  queue;
   }

   @Bean
   public Binding bindNormalOrders(){
        Binding binding=BindingBuilder.bind(normalOrdersQueue())
                        .to(ordersExchange())
                        .with("pedido.normal.#");
        return binding;
   }

   @Bean
   public Binding bindUrgentOrders(){
        Binding binding = BindingBuilder.bind(urgentOrdersQueue())
                        .to(ordersExchange())
                        .with("pedido.urgent.#");
        return binding;
   }

   @Bean
   public Binding bindFailedPayment(){
        Binding binding=BindingBuilder.bind(failedPaymentQueue())
                        .to(ordersExchange())
                        .with("pago.fallido.#");
        return binding;
   }

   @Bean
   public Binding bindDlq(){
        Binding binding=BindingBuilder.bind(dlqQueue())
                        .to(dlxExchange());
        return binding;
                       
   }

}