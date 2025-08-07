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

	//deixei as tuas apiKey/apiSecret comentadas. qnd tiveres a testar troca pelas minhas.
	//n precisas de  guardar o acessToken
	private static final String apiKey = "dslhb3lipl6tlgy"; //"63o4cjkcd7x6gmr";
	private static final String apiSecret = "l9wqgmprbuvgpz5"; //"tpw2y9o8tkgkewf";
	private static final String accessTokenStr = "sl.B2AZeYo_vqGNymOhmV1bJwA5fh5FaA6ARvdM7YG6XBCSha3sn_cF6ds0FvydFNKI1Wcnmt25dQXt4XONQgdz1yeP_mwljAL4fsQlq6wjFRQurNZU-WqrrXWm7qN_Q8hlK3GGxD-QJRWSnyO_-tqAn3M";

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

        deleteFile.setPayload(json.toJson(new DeleteFileArgs("/" + fileName)));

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

