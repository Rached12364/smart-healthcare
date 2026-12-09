package com.msd.healthcare.telemetry.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * Service 4 : Telemetrie medicale &amp; alertes urgence temps reel
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.53.0)",
    comments = "Source: telemetry.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class TelemetryServiceGrpc {

  private TelemetryServiceGrpc() {}

  public static final String SERVICE_NAME = "telemetry.TelemetryService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.msd.healthcare.telemetry.grpc.VitalSign,
      com.msd.healthcare.telemetry.grpc.Alert> getStreamVitalsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "StreamVitals",
      requestType = com.msd.healthcare.telemetry.grpc.VitalSign.class,
      responseType = com.msd.healthcare.telemetry.grpc.Alert.class,
      methodType = io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
  public static io.grpc.MethodDescriptor<com.msd.healthcare.telemetry.grpc.VitalSign,
      com.msd.healthcare.telemetry.grpc.Alert> getStreamVitalsMethod() {
    io.grpc.MethodDescriptor<com.msd.healthcare.telemetry.grpc.VitalSign, com.msd.healthcare.telemetry.grpc.Alert> getStreamVitalsMethod;
    if ((getStreamVitalsMethod = TelemetryServiceGrpc.getStreamVitalsMethod) == null) {
      synchronized (TelemetryServiceGrpc.class) {
        if ((getStreamVitalsMethod = TelemetryServiceGrpc.getStreamVitalsMethod) == null) {
          TelemetryServiceGrpc.getStreamVitalsMethod = getStreamVitalsMethod =
              io.grpc.MethodDescriptor.<com.msd.healthcare.telemetry.grpc.VitalSign, com.msd.healthcare.telemetry.grpc.Alert>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.BIDI_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "StreamVitals"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.msd.healthcare.telemetry.grpc.VitalSign.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.msd.healthcare.telemetry.grpc.Alert.getDefaultInstance()))
              .setSchemaDescriptor(new TelemetryServiceMethodDescriptorSupplier("StreamVitals"))
              .build();
        }
      }
    }
    return getStreamVitalsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.msd.healthcare.telemetry.grpc.SubscribeRequest,
      com.msd.healthcare.telemetry.grpc.Alert> getSubscribeAlertsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SubscribeAlerts",
      requestType = com.msd.healthcare.telemetry.grpc.SubscribeRequest.class,
      responseType = com.msd.healthcare.telemetry.grpc.Alert.class,
      methodType = io.grpc.MethodDescriptor.MethodType.SERVER_STREAMING)
  public static io.grpc.MethodDescriptor<com.msd.healthcare.telemetry.grpc.SubscribeRequest,
      com.msd.healthcare.telemetry.grpc.Alert> getSubscribeAlertsMethod() {
    io.grpc.MethodDescriptor<com.msd.healthcare.telemetry.grpc.SubscribeRequest, com.msd.healthcare.telemetry.grpc.Alert> getSubscribeAlertsMethod;
    if ((getSubscribeAlertsMethod = TelemetryServiceGrpc.getSubscribeAlertsMethod) == null) {
      synchronized (TelemetryServiceGrpc.class) {
        if ((getSubscribeAlertsMethod = TelemetryServiceGrpc.getSubscribeAlertsMethod) == null) {
          TelemetryServiceGrpc.getSubscribeAlertsMethod = getSubscribeAlertsMethod =
              io.grpc.MethodDescriptor.<com.msd.healthcare.telemetry.grpc.SubscribeRequest, com.msd.healthcare.telemetry.grpc.Alert>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.SERVER_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SubscribeAlerts"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.msd.healthcare.telemetry.grpc.SubscribeRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.msd.healthcare.telemetry.grpc.Alert.getDefaultInstance()))
              .setSchemaDescriptor(new TelemetryServiceMethodDescriptorSupplier("SubscribeAlerts"))
              .build();
        }
      }
    }
    return getSubscribeAlertsMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static TelemetryServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<TelemetryServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<TelemetryServiceStub>() {
        @java.lang.Override
        public TelemetryServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new TelemetryServiceStub(channel, callOptions);
        }
      };
    return TelemetryServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static TelemetryServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<TelemetryServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<TelemetryServiceBlockingStub>() {
        @java.lang.Override
        public TelemetryServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new TelemetryServiceBlockingStub(channel, callOptions);
        }
      };
    return TelemetryServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static TelemetryServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<TelemetryServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<TelemetryServiceFutureStub>() {
        @java.lang.Override
        public TelemetryServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new TelemetryServiceFutureStub(channel, callOptions);
        }
      };
    return TelemetryServiceFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * Service 4 : Telemetrie medicale &amp; alertes urgence temps reel
   * </pre>
   */
  public static abstract class TelemetryServiceImplBase implements io.grpc.BindableService {

    /**
     * <pre>
     * Capteur IoT -&gt; centrale : flux continu de constantes, alertes renvoyees en retour (bidirectionnel)
     * </pre>
     */
    public io.grpc.stub.StreamObserver<com.msd.healthcare.telemetry.grpc.VitalSign> streamVitals(
        io.grpc.stub.StreamObserver<com.msd.healthcare.telemetry.grpc.Alert> responseObserver) {
      return io.grpc.stub.ServerCalls.asyncUnimplementedStreamingCall(getStreamVitalsMethod(), responseObserver);
    }

    /**
     * <pre>
     * Centrale -&gt; abonnes (orchestrateur) : flux d'alertes critiques (server streaming)
     * </pre>
     */
    public void subscribeAlerts(com.msd.healthcare.telemetry.grpc.SubscribeRequest request,
        io.grpc.stub.StreamObserver<com.msd.healthcare.telemetry.grpc.Alert> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSubscribeAlertsMethod(), responseObserver);
    }

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
          .addMethod(
            getStreamVitalsMethod(),
            io.grpc.stub.ServerCalls.asyncBidiStreamingCall(
              new MethodHandlers<
                com.msd.healthcare.telemetry.grpc.VitalSign,
                com.msd.healthcare.telemetry.grpc.Alert>(
                  this, METHODID_STREAM_VITALS)))
          .addMethod(
            getSubscribeAlertsMethod(),
            io.grpc.stub.ServerCalls.asyncServerStreamingCall(
              new MethodHandlers<
                com.msd.healthcare.telemetry.grpc.SubscribeRequest,
                com.msd.healthcare.telemetry.grpc.Alert>(
                  this, METHODID_SUBSCRIBE_ALERTS)))
          .build();
    }
  }

  /**
   * <pre>
   * Service 4 : Telemetrie medicale &amp; alertes urgence temps reel
   * </pre>
   */
  public static final class TelemetryServiceStub extends io.grpc.stub.AbstractAsyncStub<TelemetryServiceStub> {
    private TelemetryServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected TelemetryServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new TelemetryServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * Capteur IoT -&gt; centrale : flux continu de constantes, alertes renvoyees en retour (bidirectionnel)
     * </pre>
     */
    public io.grpc.stub.StreamObserver<com.msd.healthcare.telemetry.grpc.VitalSign> streamVitals(
        io.grpc.stub.StreamObserver<com.msd.healthcare.telemetry.grpc.Alert> responseObserver) {
      return io.grpc.stub.ClientCalls.asyncBidiStreamingCall(
          getChannel().newCall(getStreamVitalsMethod(), getCallOptions()), responseObserver);
    }

    /**
     * <pre>
     * Centrale -&gt; abonnes (orchestrateur) : flux d'alertes critiques (server streaming)
     * </pre>
     */
    public void subscribeAlerts(com.msd.healthcare.telemetry.grpc.SubscribeRequest request,
        io.grpc.stub.StreamObserver<com.msd.healthcare.telemetry.grpc.Alert> responseObserver) {
      io.grpc.stub.ClientCalls.asyncServerStreamingCall(
          getChannel().newCall(getSubscribeAlertsMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * <pre>
   * Service 4 : Telemetrie medicale &amp; alertes urgence temps reel
   * </pre>
   */
  public static final class TelemetryServiceBlockingStub extends io.grpc.stub.AbstractBlockingStub<TelemetryServiceBlockingStub> {
    private TelemetryServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected TelemetryServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new TelemetryServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * Centrale -&gt; abonnes (orchestrateur) : flux d'alertes critiques (server streaming)
     * </pre>
     */
    public java.util.Iterator<com.msd.healthcare.telemetry.grpc.Alert> subscribeAlerts(
        com.msd.healthcare.telemetry.grpc.SubscribeRequest request) {
      return io.grpc.stub.ClientCalls.blockingServerStreamingCall(
          getChannel(), getSubscribeAlertsMethod(), getCallOptions(), request);
    }
  }

  /**
   * <pre>
   * Service 4 : Telemetrie medicale &amp; alertes urgence temps reel
   * </pre>
   */
  public static final class TelemetryServiceFutureStub extends io.grpc.stub.AbstractFutureStub<TelemetryServiceFutureStub> {
    private TelemetryServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected TelemetryServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new TelemetryServiceFutureStub(channel, callOptions);
    }
  }

  private static final int METHODID_SUBSCRIBE_ALERTS = 0;
  private static final int METHODID_STREAM_VITALS = 1;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final TelemetryServiceImplBase serviceImpl;
    private final int methodId;

    MethodHandlers(TelemetryServiceImplBase serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_SUBSCRIBE_ALERTS:
          serviceImpl.subscribeAlerts((com.msd.healthcare.telemetry.grpc.SubscribeRequest) request,
              (io.grpc.stub.StreamObserver<com.msd.healthcare.telemetry.grpc.Alert>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_STREAM_VITALS:
          return (io.grpc.stub.StreamObserver<Req>) serviceImpl.streamVitals(
              (io.grpc.stub.StreamObserver<com.msd.healthcare.telemetry.grpc.Alert>) responseObserver);
        default:
          throw new AssertionError();
      }
    }
  }

  private static abstract class TelemetryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    TelemetryServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.msd.healthcare.telemetry.grpc.TelemetryProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("TelemetryService");
    }
  }

  private static final class TelemetryServiceFileDescriptorSupplier
      extends TelemetryServiceBaseDescriptorSupplier {
    TelemetryServiceFileDescriptorSupplier() {}
  }

  private static final class TelemetryServiceMethodDescriptorSupplier
      extends TelemetryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    TelemetryServiceMethodDescriptorSupplier(String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (TelemetryServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new TelemetryServiceFileDescriptorSupplier())
              .addMethod(getStreamVitalsMethod())
              .addMethod(getSubscribeAlertsMethod())
              .build();
        }
      }
    }
    return result;
  }
}
