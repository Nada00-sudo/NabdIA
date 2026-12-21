package com.nabdia.users.dto;

import java.util.*;

public record Report(Summary session, List<Answer> responses) {}
