package tukano.blobs.grpc;

import io.grpc.BindableService;
import io.grpc.ServerServiceDefinition;
import io.grpc.stub.StreamObserver;
import tukano.api.java.Result;
import tukano.blobs.java.JavaBlobs;
import tukano.impl.grpc.generated_java.BlobsGrpc;
import tukano.impl.grpc.generated_java.BlobsProtoBuf.*;

import java.util.logging.Logger;

public class GrpcBlobsServerStub implements BlobsGrpc.AsyncService, BindableService {

    private static Logger Log = Logger.getLogger(GrpcBlobsServerStub.class.getName());
    private final JavaBlobs impl = new JavaBlobs();

    protected static Throwable errorCodeToStatus(Result.ErrorCode error) {
        var status = switch (error) {
            case NOT_FOUND -> io.grpc.Status.NOT_FOUND;
            case CONFLICT -> io.grpc.Status.ALREADY_EXISTS;
            case FORBIDDEN -> io.grpc.Status.PERMISSION_DENIED;
            case NOT_IMPLEMENTED -> io.grpc.Status.UNIMPLEMENTED;
            case BAD_REQUEST -> io.grpc.Status.INVALID_ARGUMENT;
            default -> io.grpc.Status.INTERNAL;
        };

        return status.asException();
    }


    @Override
    public ServerServiceDefinition bindService() {
        return BlobsGrpc.bindService(this);
    }

    @Override
    public void upload(UploadArgs request, StreamObserver<UploadResult> responseObserver) {
        String blobId = request.getBlobId();
        byte[] bytes = request.getData().toByteArray();

        Result<Void> result = impl.upload(blobId, bytes);

        if (result.isOK()) {
            responseObserver.onNext(UploadResult.newBuilder().build());
            responseObserver.onCompleted();
        } else {
            responseObserver.onError(errorCodeToStatus(result.error()));
        }
    }

    @Override
    public void download(DownloadArgs request, StreamObserver<DownloadResult> responseObserver) {
        String blobId = request.getBlobId();

        Result<byte[]> result = impl.download(blobId);

        if (result.isOK()) {
            byte[] bytes = result.value();
            responseObserver.onNext(DownloadResult.newBuilder().setChunk(com.google.protobuf.ByteString.copyFrom(bytes)).build());
            responseObserver.onCompleted();
        } else {
            responseObserver.onError(errorCodeToStatus(result.error()));
        }
    }

    @Override
    public void delete(DeleteArgs request, StreamObserver<DeleteResult> responseObserver) {
        String blobId = request.getBlobId();

        Result<Void> result = impl.delete(blobId);

        if (result.isOK()) {
            responseObserver.onNext(DeleteResult.newBuilder().build());
            responseObserver.onCompleted();
        } else {
            responseObserver.onError(errorCodeToStatus(result.error()));
        }
    }
}
