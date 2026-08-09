package com.ssafy.projectree.domain.meeting.result.graph.projection.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Getter
public class NodeEvidenceProjectionId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String nodeId;
    private String evidenceId;
}
