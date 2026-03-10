package com.example.transaction.exceptionHandler;

import io.grpc.*;
import jakarta.inject.Singleton;

@Singleton
public class GlobalGrpcExceptionHandler implements ServerInterceptor {

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {

        try {
            return next.startCall(call, headers);
        } catch (Exception e) {
            call.close(
                    Status.INTERNAL.withDescription(e.getMessage()),
                    new Metadata()
            );
            throw e;
        }
    }
}