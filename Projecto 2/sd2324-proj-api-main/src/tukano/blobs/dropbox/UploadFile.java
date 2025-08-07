package tukano.blobs.dropbox;

import java.util.logging.Logger;

import org.hsqldb.persist.Log;
import org.pac4j.scribe.builder.api.DropboxApi20;

import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.google.gson.Gson;

import tukano.blobs.dropbox.msgs.UploadFileArgs;
import tukano.blobs.java.JavaBlobs;

public class UploadFile {

	//deixei as tuas apiKey/apiSecret comentadas. qnd tiveres a testar troca pelas minhas.
	//n precisas de  guardar o acessToken
	private static final String apiKey = "dslhb3lipl6tlgy"; //"63o4cjkcd7x6gmr";
	private static final String apiSecret = "l9wqgmprbuvgpz5"; //"tpw2y9o8tkgkewf";
	private static final String accessTokenStr = "sl.B2AZeYo_vqGNymOhmV1bJwA5fh5FaA6ARvdM7YG6XBCSha3sn_cF6ds0FvydFNKI1Wcnmt25dQXt4XONQgdz1yeP_mwljAL4fsQlq6wjFRQurNZU-WqrrXWm7qN_Q8hlK3GGxD-QJRWSnyO_-tqAn3M";
	private static final String CREATE_FILE_URL = "https://content.dropboxapi.com/2/files/upload"; 
	
	private static final int HTTP_SUCCESS = 200;
	private static final String CONTENT_TYPE_HDR = "Content-Type";
	private static final String JSON_CONTENT_TYPE = "application/octet-stream";
	
	private final Gson json;
	private final OAuth20Service service;
	private final OAuth2AccessToken accessToken;

	private static final Logger Log = Logger.getLogger(UploadFile.class.getName());
		
	public UploadFile() {
		json = new Gson();
		accessToken = new OAuth2AccessToken(accessTokenStr);
		service = new ServiceBuilder(apiKey).apiSecret(apiSecret).build(DropboxApi20.INSTANCE);
	}
	
	public void execute( String fileName, byte[] bytes ) throws Exception {

		Log.info("start Upload");
		
		var createFile = new OAuthRequest(Verb.POST, CREATE_FILE_URL);
        createFile.addHeader("Dropbox-API-Arg", json.toJson(new UploadFileArgs("/" + fileName, "add", false, false, false)));
		createFile.addHeader(CONTENT_TYPE_HDR, JSON_CONTENT_TYPE);

		createFile.setPayload(bytes);

		service.signRequest(accessToken, createFile);
		
		Response r = service.execute(createFile);
		if (r.getCode() != HTTP_SUCCESS) 
			throw new RuntimeException(String.format("Failed to create file: %s, Status: %d, \nReason: %s\n", fileName, r.getCode(), r.getBody()));
	}
	
	public static void main(String[] args) throws Exception {

		var name = args[0];
		var cd = new UploadFile();
		byte[] bytes = new byte[1];

		cd.execute(name, bytes);
		System.out.println("File '" + name + "' created successfuly.");
	}

}
