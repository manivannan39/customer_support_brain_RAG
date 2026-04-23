import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Practice {

	public static void main(String[] args) {
		
	List<String> strs = new ArrayList<String>();
	strs.add("eatttnmeabdrrkjhhsjxjss");
	strs.add("aet");
	strs.add("banc");
	strs.add("ambc");
	
	Map<String,List<String>> mapped = strs.stream()
			.collect(Collectors.groupingBy(s -> {
				char[] chars = s.toCharArray();
		        Arrays.sort(chars);
		        return new String(chars);
		
	}));	
	
	System.out.println(mapped);
	
	List<String> test = strs.stream().filter(n -> n.startsWith("e")).collect(Collectors.toList());
	
	
	System.out.println(test);
	
	
	}
	
	
	

}
