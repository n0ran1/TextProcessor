import java.util.Arrays;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.junit4.SpringRunner;


@RunWith(SpringRunner.class)
public class MockSearchDocReq {

	@Value("${spring.application.name}")
	private String sourceapp;
	
	@Test
	public void generateSearchDocReq() {
//		SearchRequest req = new SearchRequest();
//		req.setSearchQueries(Arrays.asList(new SearchQueries("*", "contains", "OR", "title"),new SearchQueries("*", "contains", null, "content")));
//		req.setCollectionId("Collection-30");
//		int[] date1 = { 9, 7, 2019 };
//		int[] date2 = { 6, 7, 2019 };
//		req.setFd(new DateFilter("isBetween", date1, date2));
		//req.setFd(new DateFilters(null,null,null));
		System.out.println("\n");
		//System.out.println(MsgUtil.objToJSONString(MsgUtil.genRequest(sourceapp, req)));
		System.out.println("\n");
		//System.out.println(MsgUtil.objToJSONString(MsgUtil.genRequest(sourceapp, "Document-808")));
	}
	
}
