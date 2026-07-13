package com.morganiverson.livetrackresults.google_connection;

public class GoogleConnectionConstants {
    static final String AUTH_ENDPOINT_URL_TEMPLATE = "https://accounts.google.com/o/oauth2/v2/auth?client_id=${client_id}&response_type=code&scope=openid email&redirect_uri=${redirect_uri}&state=${state}";
    static final String TOKEN_ENDPOINT_URL = "https://oauth2.googleapis.com/token";

    static final String CLIENT_ID = "client_id";
    static final String CLIENT_SECRET = "client_secret";
    static final String REDIRECT_URI = "redirect_uri";
    static final String CODE = "code";
    static final String STATE = "state";
    static final String GRANT_TYPE = "grant_type";
}
