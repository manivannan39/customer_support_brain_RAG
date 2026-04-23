class BinarySearch {
    
    /**
     * Performs binary search on a sorted array
     * @param arr - sorted array of integers
     * @param target - element to search for
     * @return index of target if found, -1 otherwise
     */
    public int binarySearch(int[] arr, int target) {
        int left = 0;
        int right = arr.length - 1;
        
        while (left <= right) {
            int mid = left + (right - left) / 2;
            
            if (arr[mid] == target) {
                return mid;
            } else if (arr[mid] < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        
        return -1; // target not found
    }
    
    public static void main(String[] args) {
        BinarySearch bs = new BinarySearch();
        int[] arr = {1, 3, 5, 7, 9, 11, 13, 15, 17, 19};
        
        int target = 7;
        int result = bs.binarySearch(arr, target);
        
        if (result != -1) {
            System.out.println("Element found at index: " + result);
        } else {
            System.out.println("Element not found");
        }
        
        // Test with element not in array
        int target2 = 8;
        int result2 = bs.binarySearch(arr, target2);
        if (result2 != -1) {
            System.out.println("Element found at index: " + result2);
        } else {
            System.out.println("Element " + target2 + " not found");
        }
    }
}
