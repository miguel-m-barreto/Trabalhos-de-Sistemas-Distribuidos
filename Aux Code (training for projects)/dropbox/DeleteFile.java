package tukano.blobs.dropbox;

import org.pac4j.scribe.builder.api.DropboxApi20;

import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.google.gson.Gson;

import tukano.blobs.dropbox.msgs.DeleteFileArgs;
import tukano.blobs.dropbox.msgs.DownloadFileArgs;


public class DeleteFile {

	private static final String apiKey = "dslhb3lipl6tlgy";
	private static final String apiSecret = "l9wqgmprbuvgpz5";
	private static final String accessTokenStr = "sl.B12bDxQ7t4Ghwif9fIBs_Le_sT5OEJYNaPbBpLVrK2z1yhqsno_et0v-mirnI-IetZ1JiuU9zeplQKvevkLZj63-GAV4oWz654yDuercjA8YLOCoyLFDCB2durjmz-VbrH_I5MxXIwpIwT57NUtSrFY";
	
	private static final String DOWNLOAD_FILE_URL = "https://api.dropboxapi.com/2/files/delete_v2"; 
	
	private static final int HTTP_SUCCESS = 200;
	private static final String CONTENT_TYPE_HDR = "Content-Type";
	private static final String JSON_CONTENT_TYPE = "application/json";
	
	private final Gson json;
	private final OAuth20Service service;
	private final OAuth2AccessToken accessToken;

    private String reply;
		
	public DeleteFile() {
		json = new Gson();
		accessToken = new OAuth2AccessToken(accessTokenStr);
		service = new ServiceBuilder(apiKey).apiSecret(apiSecret).build(DropboxApi20.INSTANCE);
	}
	
	public void execute( String fileName ) throws Exception {
		
		var deleteFile = new OAuthRequest(Verb.POST, DOWNLOAD_FILE_URL);
        deleteFile.addHeader(CONTENT_TYPE_HDR, JSON_CONTENT_TYPE);

        deleteFile.setPayload(json.toJson(new DeleteFileArgs(fileName)));

		service.signRequest(accessToken, deleteFile);
		
		Response r = service.execute(deleteFile);
		if (r.getCode() != HTTP_SUCCESS) 
			throw new RuntimeException(String.format("Failed to download file: %s, Status: %d, \nReason: %s\n", fileName, r.getCode(), r.getBody()));

       // var reply = json.fromJson(r.getBody(), String.class);

       this.reply = r.getBody();

        System.out.println("reply = " + r.getBody());
	}

    public String getReply(){
        return this.reply;
    }
	
	public static void main(String[] args) throws Exception {

		var name = args[0];
		var cd = new DeleteFile();
		
		cd.execute(name);
		System.out.println("File '" + name + "' downloaded successfuly.");
	}

}

