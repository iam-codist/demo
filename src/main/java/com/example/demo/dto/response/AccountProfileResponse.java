package com.example.demo.dto.response;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

public record AccountProfileResponse(@JsonUnwrapped UserResponse account, boolean canReadDirectory,
                                     StudentResponse academicProfile, StudentLinkRequestResponse linkRequest) {}
