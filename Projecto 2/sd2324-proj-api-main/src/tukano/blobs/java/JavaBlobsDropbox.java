package tukano.blobs.java;

import tukano.api.java.Blobs;
import tukano.api.java.Result;
import tukano.blobs.dropbox.DeleteFile;
import tukano.blobs.dropbox.DownloadFile;
import tukano.blobs.dropbox.UploadFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.logging.Logger;

import com.github.scribejava.core.model.Response;

public class JavaBlobsDropbox implements Blobs {

    private static final Logger Log = Logger.getLogger(JavaBlobs.class.getName());

    @Override
    public Result<Void> upload(String blobId, byte[] bytes) {
        Log.info("Upload: blobId = " + blobId + " bytes = " + bytes);

        if (blobId == null) {
            Log.info("Blob not found");
            return Result.error(Result.ErrorCode.FORBIDDEN);
        }

        var uf = new UploadFile();
        try {
            uf.execute(blobId, bytes);
        } catch (Exception e) {
            e.printStackTrace();
        }


        /*try {
            File file = new File(blobId);

            if (!file.createNewFile()) {
                Log.info("conflict between blobs");
                return Result.error(Result.ErrorCode.CONFLICT);
            } else {
                Log.info("file created");
            }
            @SuppressWarnings("resource")
            OutputStream outputStream = new FileOutputStream(file);
            outputStream.write(bytes);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }*/

        Log.info("Blob uploaded successfully.");
        return Result.ok();
    }

    @Override
    public Result<byte[]> download(String blobId) {
        Log.info("Download: blobId = " + blobId);
        //byte[] bytesFromFile = new byte[4096];

        /*
        try {
            byte[] bytesFromFile = Files.readAllBytes(Paths.get(blobId));


            Log.info("Blob downloaded successfully.");
            return Result.ok(bytesFromFile);

        } catch (FileNotFoundException e) {
            return Result.error(Result.ErrorCode.NOT_FOUND);
        } catch (IOException e) {
            return Result.error(Result.ErrorCode.NOT_FOUND);
        }*/

        var df = new DownloadFile();
        try {
            Response r = df.execute(blobId);
            var inStream = r.getStream();

            byte[] buffer = new byte[inStream.available()];
            inStream.read(buffer);

            return Result.ok(buffer);

        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return Result.error(null);
        }
    }

    @Override
    public Result<Void> delete(String blobId) {
        Log.info("delete blob = " + blobId);
       /*  File file = new File(blobId);

        if (file.delete()) {
            Log.info("file deleted");
        }*/

        var delFile = new DeleteFile();
        try {
            delFile.execute(blobId);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return Result.ok();
    }
}
