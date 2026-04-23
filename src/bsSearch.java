import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class bsSearch {
    public List<List<String>> groupAnagrams(String[] strs) {
    
        Map<String,List<String>> map = new HashMap<>();

        for(String str : strs){
            char[] charr =  str.toCharArray();

            Arrays.sort(charr);

            String key = new String(charr);

            if(!map.containsKey(key)){
                map.put(key, new ArrayList<>());
            }
            
            map.get(key).add(str);
            

        }

        return new ArrayList<>(map.values());

    }
        
        


public static void main(String args[]){
    bsSearch test = new bsSearch();
    String[] strs = {"eat","tea","tan","ate","nat","bat"};
    List<List<String>> res = test.groupAnagrams(strs);
    System.out.println(res);


}

}
