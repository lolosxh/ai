import java.lang.reflect.Field;

public class text {
    // 定义一个简单的类
    static class User {
        public int age = 20;
    }

    public static void main(String[] args) throws Exception {
        // 1. 创建对象
        User u = new User();
        System.out.println("初始 age = " + u.age);

        // 2. 通过反射拿到字段元信息
        Field field = User.class.getDeclaredField("age");

        // 3. 读取字段值
        int value = (int) field.get(u);
        System.out.println("通过反射读取到的 age = " + value);

        // 4. 修改字段值
        field.set(u, 30);
        System.out.println("修改后的 age = " + u.age);

        // 5. 再次读取
        int newValue = (int) field.get(u);
        System.out.println("通过反射再次读取到的 age = " + newValue);

        // 6. 打印 Field 对象本身信息
        System.out.println("Field 对象信息: " + field);
    }

}
