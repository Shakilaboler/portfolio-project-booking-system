package com.kenzie.appserver.controller.model;

/** JSON body for every error. The web pages read the "message" field. */
public record ErrorResponse(int status, String error, String message) {
}
