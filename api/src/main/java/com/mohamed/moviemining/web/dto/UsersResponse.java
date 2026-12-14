package com.mohamed.moviemining.web.dto;

import java.util.List;

public record UsersResponse(int total, int returned, List<UserSummary> users) {
}
