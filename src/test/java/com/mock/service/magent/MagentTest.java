package com.mock.service.magent;


import com.mock.service.defs.MagentDefs;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

public class MagentTest {

    @Test
    void unsupportedRoleCase() {
        WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

        Mono<String> responseMono = client.get().uri("/magent/mbank/registration/info/" + MagentDefs.UNSUPPORTED_ROLE_PHONE + "/" + MagentDefs.UNSUPPORTED_ROLE_PIN).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
            String errorBody = ex.getResponseBodyAsString();
            return Mono.just(errorBody);
        });

        StepVerifier.create(responseMono).expectNextMatches(body -> {
            System.out.println(body);
            return body.contains("unsupported-role-code-offline");
        }).expectComplete().verify();
    }

    @Test //ок
    void userNotFoundInMbankAndMbusinessCase() {
        WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

        Mono<String> responseMono = client.get().uri("/magent/mbank/registration/info/" + MagentDefs.NOT_FOUND_IN_MBANK_AND_MBUSINESS_PHONE + "/" + MagentDefs.NOT_FOUND_IN_MBANK_AND_MBUSINESS_PIN).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
            String errorBody = ex.getResponseBodyAsString();
            return Mono.just(errorBody);
        });

        StepVerifier.create(responseMono).expectNextMatches(body -> {
            System.out.println(body);
            return body.contains("user-not-found-in-mbank-and-mbusiness") && body.contains("The user not found in mbank and mbusiness, create user in mbusiness");
        }).expectComplete().verify();
    }

    @Test //ok
    void userNotExistInMbankAndExistInMbusinessCase() {
        WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

        Mono<String> responseMono = client.get().uri("/magent/mbank/registration/info/" + MagentDefs.NOT_FOUND_IN_MBANK_AND_FOUND_MBUSINESS_PHONE + "/" + MagentDefs.NOT_FOUND_IN_MBANK_AND_FOUND_MBUSINESS_PIN).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
            String errorBody = ex.getResponseBodyAsString();
            return Mono.just(errorBody);
        });

        StepVerifier.create(responseMono).expectNextMatches(body -> {
            System.out.println(body);
            return body.contains("mbank-not-found-mbusiness-exist") && body.contains("The user pin not found in mbank, but exist in Mbusiness");
        }).expectComplete().verify();
    }

    @Test
    void existInMbankAndNotExistInMbusinessCase() {
        WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

        Mono<String> responseMono = client.get().uri("/magent/mbank/registration/info/" + MagentDefs.EXIST_IN_MBANK_NOT_EXIST_IN_MBUSINESS_NUMBER + "/" + MagentDefs.EXIST_IN_MBANK_NOT_EXIST_IN_MBUSINESS_PIN).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
            String errorBody = ex.getResponseBodyAsString();
            return Mono.just(errorBody);
        });

        StepVerifier.create(responseMono).expectNextMatches(body -> {
            System.out.println(body);
            return body.contains("{\"cftId\":\"19579241974\",\"pin\":\"00000000009\",\"email\":\"email@email.com\",\"role\":\"BANK_CLIENT\",\"mbusinessExists\":false}");
        }).expectComplete().verify();
    }

    @Test
    void onlyOneParamExistInMbusinessNotExistInMbank() {
        OnlyOneExistInMbusinessNotExistInMbank test = new OnlyOneExistInMbusinessNotExistInMbank();
        test.onlyNumberExistInMbusinessCase();
        test.onlyPinExistInMbusinessCase();
        test.onlyEmailExistInMbusinessCase();
    }

    @Test
    void existInMbankAndOneParamInMbusinessCase() {
        ExistInMbankAndOneParamExistInMbusiness test = new ExistInMbankAndOneParamExistInMbusiness();
        test.onlyNumberExistInMbusinessCase();
        test.onlyPinExistInMbusinessCase();
        test.onlyEmailExistInMbusinessCase();
    }

    static class OnlyOneExistInMbusinessNotExistInMbank {
        void onlyNumberExistInMbusinessCase() {
            WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

            Mono<String> responseMono = client.get().uri("/magent/mbank/registration/info/" + MagentDefs.ONLY_PHONE_EXIST_IN_MBUSINESS + "/" + MagentDefs.ONE_OF_PARAMETERS_EXIST_IN_MBUSINESS_PIN_1).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
                String errorBody = ex.getResponseBodyAsString();
                return Mono.just(errorBody);
            });

            StepVerifier.create(responseMono).expectNextMatches(body -> {
                        System.out.println(body);
                        return body.contains("one-of-parameters-exist-in-mbusiness") && body.contains("User already exist : phoneNumberExist true, innExist false, emailExist false, for phone number: 99900000003");
                    }
            ).expectComplete().verify();
        }

        void onlyPinExistInMbusinessCase() {
            WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

            Mono<String> responseMono = client.get().uri("/magent/mbank/registration/info/" + MagentDefs.ONLY_PIN_EXIST_IN_MBUSINESS_PHONE + "/" + MagentDefs.ONLY_PIN_EXIST_IN_MBUSINESS_PIN).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
                String errorBody = ex.getResponseBodyAsString();
                return Mono.just(errorBody);
            });

            StepVerifier.create(responseMono).expectNextMatches(body -> body.contains("one-of-parameters-exist-in-mbusiness") && body.contains("User already exist : phoneNumberExist false, innExist true, emailExist false, for phone number: 99900000004")).expectComplete().verify();
        }

        void onlyEmailExistInMbusinessCase() {
            WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

            Mono<String> responseMono = client.get().uri("/magent/mbank/registration/info/" + MagentDefs.ONLY_EMAIL_EXIST_IN_MBUSINESS_PHONE + "/" + MagentDefs.ONLY_EMAIL_EXIST_IN_MBUSINESS_PIN).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
                String errorBody = ex.getResponseBodyAsString();
                return Mono.just(errorBody);
            });

            StepVerifier.create(responseMono).expectNextMatches(body -> body.contains("one-of-parameters-exist-in-mbusiness") && body.contains("User already exist : phoneNumberExist false, innExist false, emailExist true, for phone number: 99900000005")).expectComplete().verify();
        }
    }

    static class ExistInMbankAndOneParamExistInMbusiness {
        void onlyNumberExistInMbusinessCase() {
            WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

            Mono<String> responseMono = client.get().uri("/magent/mbank/registration/info/" + MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PHONE_1 + "/" + MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PIN_1).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
                String errorBody = ex.getResponseBodyAsString();
                return Mono.just(errorBody);
            });

            StepVerifier.create(responseMono).expectNextMatches(body -> body.contains("one-of-parameters-exist-in-mbusiness") && body.contains("User already exist : phoneNumberExist true, innExist false, emailExist false, for phone number: 99900000006")

            ).expectComplete().verify();
        }

        void onlyPinExistInMbusinessCase() {
            WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

            Mono<String> responseMono = client.get().uri("/magent/mbank/registration/info/" + MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PHONE_2 + "/" + MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PIN_2).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
                String errorBody = ex.getResponseBodyAsString();
                return Mono.just(errorBody);
            });

            StepVerifier.create(responseMono).expectNextMatches(body -> body.contains("one-of-parameters-exist-in-mbusiness") && body.contains("User already exist : phoneNumberExist false, innExist true, emailExist false, for phone number: 99900000007")).expectComplete().verify();
        }

        void onlyEmailExistInMbusinessCase() {
            WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

            Mono<String> responseMono = client.get().uri("/magent/mbank/registration/info/" + MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PHONE_3 + "/" + MagentDefs.EXIST_IN_MBUSINESS_AND_MBANK_ONLY_PIN_3).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
                String errorBody = ex.getResponseBodyAsString();
                return Mono.just(errorBody);
            });

            StepVerifier.create(responseMono).expectNextMatches(body -> body.contains("one-of-parameters-exist-in-mbusiness") && body.contains("User already exist : phoneNumberExist false, innExist false, emailExist true, for phone number: 99900000008")).expectComplete().verify();
        }
    }

    @Test
    void notEqualsPinMbankAndExistInMbusinessCase() {
        Mono<String> responseMono = executeTestQuery(MagentDefs.PIN_NOT_EQUALS_NUMBER_EXIST_IN_MBUSINESS, MagentDefs.PIN_NOT_EQUALS_PIN_EXIST_IN_MBUSINESS);

        StepVerifier.create(responseMono).expectNextMatches(body -> {
            System.out.println(body);
            return body.contains("mbank-not-found-mbusiness-exist") && body.contains("The user pin not equals with mbank pin, and user already exist in Mbusiness");
        }).expectComplete().verify();
    }

    @Test
    void notEqualsPinMbankAndNotExistInMbusinessCase() {
        Mono<String> responseMono = executeTestQuery(MagentDefs.PIN_NOT_EQUALS_NUMBER_NOT_EXIST_IN_MBUSINESS, MagentDefs.PIN_NOT_EQUALS_PIN_NOT_EXIST_IN_MBUSINESS);
        StepVerifier.create(responseMono).expectNextMatches(body -> {
            System.out.println();
            return body.contains("user-not-found-in-mbank-and-mbusiness") && body.contains("The users pin not equals with pin from mbank, create user in mbusiness");
        }).expectComplete().verify();
    }


    @Test
    void userExistInMbankAndMbusinessCase() {
        Mono<String> responseMono = executeTestQuery(MagentDefs.EXIST_IN_MBANK_AND_MBUSINESS_PHONE, MagentDefs.EXIST_IN_MBANK_AND_MBUSINESS_PHONE_PIN);
        StepVerifier.create(responseMono).expectNextMatches(body -> {
            System.out.println(body);
            return body.contains("{\"cftId\":\"19579241974\",\"pin\":\"00000000012\",\"email\":\"email@email.com\",\"role\":\"BANK_CLIENT\",\"mbusinessExists\":true}");
        }).expectComplete().verify();
    }

    @Test
    void emailExistInMbankAndMbusinessCase() {
        Mono<String> responseMono = executeTestQuery(MagentDefs.EMAIL_EXIST_IN_MBUSINESS_PHONE, MagentDefs.EMAIL_EXIST_IN_MBUSINESS_PIN);

        StepVerifier.create(responseMono).expectNextMatches(body -> {
            System.out.println(body);
            return body.contains("{\"cftId\":\"19579241974\",\"pin\":\"00000000013\",\"email\":\"email@email.com\",\"role\":\"BANK_CLIENT\",\"mbusinessExists\":false}");
        }).expectComplete().verify();
    }

    private Mono<String> executeTestQuery(String phone, String pin) {
        WebClient client = WebClient.builder().baseUrl("http://localhost:8081").defaultHeader("x-api-key", "test").build();

        return client.get().uri("/magent/mbank/registration/info/" + phone + "/" + pin).retrieve().bodyToMono(String.class).onErrorResume(WebClientResponseException.class, ex -> {
            String errorBody = ex.getResponseBodyAsString();
            return Mono.just(errorBody);
        });
    }

}
