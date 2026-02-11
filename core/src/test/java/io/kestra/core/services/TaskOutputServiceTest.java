package io.kestra.core.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.kestra.core.junit.annotations.ExecuteFlow;
import io.kestra.core.junit.annotations.KestraTest;
import io.kestra.core.models.executions.Execution;
import io.kestra.core.models.flows.State;
import io.kestra.core.serializers.JacksonMapper;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@KestraTest(startRunner = true)
class TaskOutputServiceTest {
    @Inject
    private TaskOutputService taskOutputService;

    @Test
    @ExecuteFlow("flows/valids/each-switch.yaml")
    void outputsEachSwitch(Execution execution) throws JsonProcessingException {
        assertThat(execution.getState().getCurrent()).isEqualTo(State.Type.SUCCESS);
        assertThat(execution.getTaskRunList()).hasSize(12);

        Map<String, Object> outputs = taskOutputService.computeOutputs(execution);
        assertThat(outputs).hasSize(10);
        String json = JacksonMapper.ofJson().writeValueAsString(outputs);
        assertThat(json).isEqualTo("{\"2-1_each\":{},\"2_each\":{},\"2_end\":{\"value\":\"2_end\"},\"2-1_switch-letter-a\":{\"a\":{\"value\":\"2-1_switch-letter-a\"}},\"2-1_switch-letter-b\":{\"b\":{\"value\":\"2-1_switch-letter-b\"}},\"2-1-1_switch\":{\"b\":{\"1\":{\"defaults\":false,\"value\":\"1\"},\"2\":{\"defaults\":false,\"value\":\"2\"}}},\"2-1_switch\":{\"a\":{\"defaults\":false,\"value\":\"a\"},\"b\":{\"defaults\":false,\"value\":\"b\"}},\"2-1-1_switch-number-1\":{\"b\":{\"1\":{\"value\":\"1\"}}},\"t1\":{\"value\":\"t1\"},\"2-1-1_switch-number-2\":{\"b\":{\"2\":{\"value\":\"2 b\"}}}}");
    }

    @Test
    @ExecuteFlow("flows/valids/each-object-in-list.yaml")
    void outputsEachObjectInList(Execution execution) throws JsonProcessingException {
        assertThat(execution.getState().getCurrent()).isEqualTo(State.Type.SUCCESS);
        assertThat(execution.getTaskRunList()).hasSize(8);

        Map<String, Object> outputs = taskOutputService.computeOutputs(execution);
        assertThat(outputs).hasSize(5);

        String json = JacksonMapper.ofJson().writeValueAsString(outputs);
        assertThat(json).isEqualTo("{\"not-json\":{\"value 1\":{\"value\":\"not-json > STRING > value 1\"}},\"2_end\":{\"value\":\"2_end\"},\"1_each\":{},\"json\":{\"{\\\"value\\\":\\\"my-value\\\",\\\"key\\\":\\\"my-key\\\"}\":{\"value\":\"json > JSON > [\\\"my-key\\\"] > [\\\"my-value\\\"]\"},\"{\\\"value\\\":{\\\"sub\\\":1,\\\"bool\\\":true},\\\"key\\\":\\\"my-complex\\\"}\":{\"value\":\"json > JSON > [\\\"my-complex\\\"] > [{\\\"sub\\\":1,\\\"bool\\\":true}]\"}},\"is-json\":{\"{\\\"value\\\":\\\"my-value\\\",\\\"key\\\":\\\"my-key\\\"}\":{\"defaults\":true,\"value\":\"true\"},\"{\\\"value\\\":{\\\"sub\\\":1,\\\"bool\\\":true},\\\"key\\\":\\\"my-complex\\\"}\":{\"defaults\":true,\"value\":\"true\"},\"value 1\":{\"defaults\":false,\"value\":\"false\"}}}");
    }

    @Test
    @ExecuteFlow("flows/valids/if-in-flowable.yaml")
    void outputsIfInFlowable(Execution execution) throws JsonProcessingException {
        assertThat(execution.getState().getCurrent()).isEqualTo(State.Type.SUCCESS);
        assertThat(execution.getTaskRunList()).hasSize(8);

        Map<String, Object> outputs = taskOutputService.computeOutputs(execution);
        assertThat(outputs).hasSize(4);

        String json = JacksonMapper.ofJson().writeValueAsString(outputs);
        assertThat(json).isEqualTo("{\"after_if\":{\"value 2\":{\"value\":\"After if: value 2\"}},\"before_if\":{\"value 3\":{\"value\":\"Before if: value 3\"},\"value 2\":{\"value\":\"Before if: value 2\"},\"value 1\":{\"value\":\"Before if: value 1\"}},\"for_each\":{},\"if\":{\"value 3\":{\"evaluationResult\":false},\"value 2\":{\"evaluationResult\":true},\"value 1\":{\"evaluationResult\":false}}}");
    }

    @Test
    @ExecuteFlow("flows/valids/waitfor-multiple-tasks.yaml")
    void outputsWaitForMultipleTasks(Execution execution) throws JsonProcessingException {
        assertThat(execution.getState().getCurrent()).isEqualTo(State.Type.SUCCESS);
        assertThat(execution.getTaskRunList()).hasSize(3);

        Map<String, Object> outputs = taskOutputService.computeOutputs(execution);
        assertThat(outputs).hasSize(3);

        String json = JacksonMapper.ofJson().writeValueAsString(outputs);
        assertThat(json).isEqualTo("{\"output_values\":{\"values\":{\"count\":\"4\"}},\"echo\":{},\"waitfor\":{\"iterationCount\":3}}");
    }
}