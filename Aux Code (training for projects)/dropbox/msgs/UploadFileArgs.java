package tukano.blobs.dropbox.msgs;

public record UploadFileArgs(String path, String mode, boolean autorename, boolean mute, boolean strict_conflict) {
}
