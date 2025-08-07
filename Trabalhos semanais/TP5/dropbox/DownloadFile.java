package lab8.dropbox;

import org.pac4j.scribe.builder.api.DropboxApi20;

import com.github.scribejava.core.builder.ServiceBuilder;
import com.github.scribejava.core.model.OAuth2AccessToken;
import com.github.scribejava.core.model.OAuthRequest;
import com.github.scribejava.core.model.Response;
import com.github.scribejava.core.model.Verb;
import com.github.scribejava.core.oauth.OAuth20Service;
import com.google.gson.Gson;

import lab8.dropbox.msgs.UploadFileArgs;
import lab8.dropbox.msgs.CreateFolderV2Args;
import lab8.dropbox.msgs.DownloadFileArgs;
import lab8.dropbox.msgs.ListFolderReturn;

public class DownloadFile {

	private static final String apiKey = "lknqumx23h9nncn";
	private static final String apiSecret = "bi3qrzxbk5s0tzf";
	private static final String accessTokenStr = "sl.B1gyGcVDUFGsi4HhGo1PPphJg3DCbAnwQAphqX5fsY3ApNreSlXIYnuvVG5Q-M4Xn8SF7CslEry_kaLRTrdHiYH6BGkFidFop-0tP_VhqlG4Cd4NX3L4oEpxyEvyYGbrWJYok77-fxrhxl8";
	
	private static final String DOWNLOAD_FILE_URL = "https://content.dropboxapi.com/2/files/download"; 
	
	private static final int HTTP_SUCCESS = 200;
	private static final String CONTENT_TYPE_HDR = "Content-Type";
	private static final String JSON_CONTENT_TYPE = "text/plain";
	
	private final Gson json;
	private final OAuth20Service service;
	private final OAuth2AccessToken accessToken;

    private String reply;
		
	public DownloadFile() {
		json = new Gson();
		accessToken = new OAuth2AccessToken(accessTokenStr);
		service = new ServiceBuilder(apiKey).apiSecret(apiSecret).build(DropboxApi20.INSTANCE);
	}
	
	public void execute( String fileName ) throws Exception {
		
		var createFile = new OAuthRequest(Verb.POST, DOWNLOAD_FILE_URL);
        createFile.addHeader("Dropbox-API-Arg", json.toJson(new DownloadFileArgs("/teste1.txt")));
        createFile.addHeader(CONTENT_TYPE_HDR, JSON_CONTENT_TYPE);

		service.signRequest(accessToken, createFile);
		
		Response r = service.execute(createFile);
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
		var cd = new DownloadFile();
		
		cd.execute(name);
		System.out.println("File '" + name + "' downloaded successfuly.");
	}

}
