package com.tdou.burptoolkit.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class InfoGenerationService
{
    private static final TemplateSnippet[] HELLO_WORLD_TEMPLATES = {
            new TemplateSnippet("ASP", "<% response.write(\"hello,world\") %>"),
            new TemplateSnippet("ASPX", "<%@ Page Language=\"C#\"%>\n<% Response.Write(\"hello,world\"); %>"),
            new TemplateSnippet("PHP", "<?php echo\"hello world\";?>"),
            new TemplateSnippet("JSP", "<%\nout.println(\"Hello World\");\n%>")
    };

    private static final String[] SURNAMES = {
            "赵", "钱", "孙", "李", "周", "吴", "郑", "王", "冯", "陈", "杨", "朱", "许", "何", "吕", "施",
            "张", "谢", "邹", "章", "范", "韦", "方", "唐", "贺", "黄", "宋", "郭", "徐", "林", "胡", "高"
    };

    private static final String[] GIVEN_CHARS = {
            "一", "子", "文", "明", "远", "安", "宁", "嘉", "泽", "辰", "景", "然", "思", "语", "涵", "昕",
            "梓", "睿", "成", "航", "雨", "欣", "卓", "宸", "清", "知", "承", "言", "若", "书", "雅", "乐"
    };

    private static final PhonePrefix[] PHONE_PREFIXES = {
            new PhonePrefix("134", "中国移动"), new PhonePrefix("135", "中国移动"), new PhonePrefix("136", "中国移动"),
            new PhonePrefix("137", "中国移动"), new PhonePrefix("138", "中国移动"), new PhonePrefix("139", "中国移动"),
            new PhonePrefix("150", "中国移动"), new PhonePrefix("151", "中国移动"), new PhonePrefix("152", "中国移动"),
            new PhonePrefix("157", "中国移动"), new PhonePrefix("158", "中国移动"), new PhonePrefix("159", "中国移动"),
            new PhonePrefix("178", "中国移动"), new PhonePrefix("182", "中国移动"), new PhonePrefix("183", "中国移动"),
            new PhonePrefix("184", "中国移动"), new PhonePrefix("187", "中国移动"), new PhonePrefix("188", "中国移动"),
            new PhonePrefix("198", "中国移动"), new PhonePrefix("130", "中国联通"), new PhonePrefix("131", "中国联通"),
            new PhonePrefix("132", "中国联通"), new PhonePrefix("145", "中国联通"), new PhonePrefix("155", "中国联通"),
            new PhonePrefix("156", "中国联通"), new PhonePrefix("166", "中国联通"), new PhonePrefix("171", "中国联通"),
            new PhonePrefix("175", "中国联通"), new PhonePrefix("176", "中国联通"), new PhonePrefix("185", "中国联通"),
            new PhonePrefix("186", "中国联通"), new PhonePrefix("133", "中国电信"), new PhonePrefix("149", "中国电信"),
            new PhonePrefix("153", "中国电信"), new PhonePrefix("173", "中国电信"), new PhonePrefix("177", "中国电信"),
            new PhonePrefix("180", "中国电信"), new PhonePrefix("181", "中国电信"), new PhonePrefix("189", "中国电信"),
            new PhonePrefix("199", "中国电信")
    };

    private static final Region[] REGIONS = {
            new Region("110101", "北京市东城区"), new Region("110105", "北京市朝阳区"),
            new Region("310101", "上海市黄浦区"), new Region("310115", "上海市浦东新区"),
            new Region("440304", "广东省深圳市福田区"), new Region("440305", "广东省深圳市南山区"),
            new Region("440106", "广东省广州市天河区"), new Region("330106", "浙江省杭州市西湖区"),
            new Region("320102", "江苏省南京市玄武区"), new Region("510104", "四川省成都市锦江区"),
            new Region("420106", "湖北省武汉市武昌区"), new Region("610102", "陕西省西安市新城区"),
            new Region("500103", "重庆市渝中区"), new Region("350203", "福建省厦门市思明区")
    };

    private static final BankPrefix[] BANK_PREFIXES = {
            new BankPrefix("622200", "中国工商银行牡丹灵通卡"),
            new BankPrefix("622848", "中国农业银行世纪通宝借记卡"),
            new BankPrefix("622760", "中国银行中银都市卡"),
            new BankPrefix("622280", "中国建设银行支付宝龙卡"),
            new BankPrefix("622260", "交通银行太平洋卡"),
            new BankPrefix("622690", "中信银行理财宝卡"),
            new BankPrefix("622655", "中国光大银行"),
            new BankPrefix("622636", "华夏银行人民币卡"),
            new BankPrefix("622600", "中国民生银行"),
            new BankPrefix("622588", "招商银行一卡通"),
            new BankPrefix("622901", "兴业银行"),
            new BankPrefix("622521", "浦发银行东方卡"),
            new BankPrefix("622188", "中国邮政储蓄绿卡")
    };

    private static final String CREDIT_CODE_CHARS = "0123456789ABCDEFGHJKLMNPQRTUWXY";
    private static final int[] CREDIT_CODE_WEIGHTS = {1, 3, 9, 27, 19, 26, 16, 17, 20, 29, 25, 13, 8, 24, 10, 30, 28};
    private static final int[] ORG_CODE_WEIGHTS = {3, 7, 9, 10, 5, 8, 4, 2};
    private static final DateTimeFormatter ID_DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;

    public GeneratedInfo generateAll()
    {
        GeneratedField name = generateName();
        GeneratedField phone = generatePhone();
        GeneratedField idCard = generateIdCard();
        GeneratedField socialCreditCode = generateSocialCreditCode();
        GeneratedField organizationCode = generateOrganizationCode();
        GeneratedField bankCard = generateBankCard();
        return new GeneratedInfo(name, phone, idCard, socialCreditCode, organizationCode, bankCard);
    }

    public TemplateSnippet[] helloWorldTemplates()
    {
        return HELLO_WORLD_TEMPLATES.clone();
    }

    private GeneratedField generateName()
    {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        String surname = pick(SURNAMES);
        int givenLength = random.nextBoolean() ? 1 : 2;
        StringBuilder builder = new StringBuilder(surname);
        for (int i = 0; i < givenLength; i++)
        {
            builder.append(pick(GIVEN_CHARS));
        }
        return new GeneratedField("姓名", builder.toString(), "随机中文姓名");
    }

    private GeneratedField generatePhone()
    {
        PhonePrefix prefix = pick(PHONE_PREFIXES);
        String value = prefix.prefix + randomDigits(8);
        return new GeneratedField("手机号", value, prefix.carrier);
    }

    private GeneratedField generateIdCard()
    {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Region region = pick(REGIONS);
        LocalDate start = LocalDate.of(1970, 1, 1);
        LocalDate date = start.plusDays(random.nextLong(LocalDate.of(2005, 12, 31).toEpochDay() - start.toEpochDay() + 1));
        String sequence = String.format("%03d", random.nextInt(1, 1000));
        String body = region.code + ID_DATE_FORMAT.format(date) + sequence;
        String value = body + idCardCheckDigit(body);
        String detail = region.name + "，出生日期 " + ID_DATE_FORMAT.format(date);
        return new GeneratedField("身份证号", value, detail);
    }

    private GeneratedField generateSocialCreditCode()
    {
        String registration = pick(new String[]{"1", "2", "3", "4", "5", "9", "A", "N", "Y"});
        String subject = pick(new String[]{"1", "2", "3", "9"});
        String region = pick(REGIONS).code;
        String organizationCode = rawOrganizationCode();
        String body = registration + subject + region + organizationCode;
        String value = body + socialCreditCheckDigit(body);
        return new GeneratedField("统一社会信用代码", value, "按统一社会信用代码校验位生成");
    }

    private GeneratedField generateOrganizationCode()
    {
        String raw = rawOrganizationCode();
        String value = raw.substring(0, 8) + "-" + raw.substring(8);
        return new GeneratedField("组织机构代码", value, "按组织机构代码校验位生成");
    }

    private GeneratedField generateBankCard()
    {
        BankPrefix prefix = pick(BANK_PREFIXES);
        String body = prefix.prefix + randomDigits(15 - prefix.prefix.length());
        String value = body + luhnCheckDigit(body);
        return new GeneratedField("银行卡号", value, prefix.bankName + "，Luhn 校验");
    }

    private String rawOrganizationCode()
    {
        String body = String.valueOf(ThreadLocalRandom.current().nextInt(1, 9)) + randomDigits(7);
        return body + organizationCheckDigit(body);
    }

    private String idCardCheckDigit(String body)
    {
        int[] weights = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
        char[] checks = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};
        int sum = 0;
        for (int i = 0; i < body.length(); i++)
        {
            sum += Character.digit(body.charAt(i), 10) * weights[i];
        }
        return String.valueOf(checks[sum % 11]);
    }

    private String organizationCheckDigit(String body)
    {
        int sum = 0;
        for (int i = 0; i < body.length(); i++)
        {
            sum += Character.digit(body.charAt(i), 10) * ORG_CODE_WEIGHTS[i];
        }
        int check = 11 - sum % 11;
        if (check == 11)
        {
            return "0";
        }
        if (check == 10)
        {
            return "X";
        }
        return String.valueOf(check);
    }

    private String socialCreditCheckDigit(String body)
    {
        int sum = 0;
        for (int i = 0; i < body.length(); i++)
        {
            sum += CREDIT_CODE_CHARS.indexOf(body.charAt(i)) * CREDIT_CODE_WEIGHTS[i];
        }
        int check = 31 - sum % 31;
        if (check == 31)
        {
            check = 0;
        }
        return CREDIT_CODE_CHARS.substring(check, check + 1);
    }

    private String luhnCheckDigit(String body)
    {
        int sum = 0;
        boolean doubleDigit = true;
        for (int i = body.length() - 1; i >= 0; i--)
        {
            int digit = Character.digit(body.charAt(i), 10);
            if (doubleDigit)
            {
                digit *= 2;
                if (digit > 9)
                {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return String.valueOf((10 - sum % 10) % 10);
    }

    private String randomDigits(int length)
    {
        StringBuilder builder = new StringBuilder(length);
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < length; i++)
        {
            builder.append(random.nextInt(10));
        }
        return builder.toString();
    }

    private <T> T pick(T[] values)
    {
        return values[ThreadLocalRandom.current().nextInt(values.length)];
    }

    public static final class GeneratedInfo
    {
        private final GeneratedField name;
        private final GeneratedField phone;
        private final GeneratedField idCard;
        private final GeneratedField socialCreditCode;
        private final GeneratedField organizationCode;
        private final GeneratedField bankCard;

        private GeneratedInfo(GeneratedField name, GeneratedField phone, GeneratedField idCard,
                              GeneratedField socialCreditCode, GeneratedField organizationCode, GeneratedField bankCard)
        {
            this.name = name;
            this.phone = phone;
            this.idCard = idCard;
            this.socialCreditCode = socialCreditCode;
            this.organizationCode = organizationCode;
            this.bankCard = bankCard;
        }

        public GeneratedField name()
        {
            return name;
        }

        public GeneratedField phone()
        {
            return phone;
        }

        public GeneratedField idCard()
        {
            return idCard;
        }

        public GeneratedField socialCreditCode()
        {
            return socialCreditCode;
        }

        public GeneratedField organizationCode()
        {
            return organizationCode;
        }

        public GeneratedField bankCard()
        {
            return bankCard;
        }

        public String formatBlock()
        {
            StringBuilder builder = new StringBuilder();
            appendField(builder, name);
            appendField(builder, phone);
            appendField(builder, idCard);
            appendField(builder, socialCreditCode);
            appendField(builder, organizationCode);
            appendField(builder, bankCard);
            return builder.toString();
        }

        private void appendField(StringBuilder builder, GeneratedField field)
        {
            builder.append(field.label()).append(": ").append(field.value()).append('\n');
            if (!field.detail().isEmpty())
            {
                builder.append("  ").append(field.detail()).append('\n');
            }
        }
    }

    public static final class TemplateSnippet
    {
        private final String label;
        private final String content;

        private TemplateSnippet(String label, String content)
        {
            this.label = label;
            this.content = content;
        }

        public String label()
        {
            return label;
        }

        public String content()
        {
            return content;
        }
    }

    public static final class GeneratedField
    {
        private final String label;
        private final String value;
        private final String detail;

        private GeneratedField(String label, String value, String detail)
        {
            this.label = label;
            this.value = value;
            this.detail = detail == null ? "" : detail;
        }

        public String label()
        {
            return label;
        }

        public String value()
        {
            return value;
        }

        public String detail()
        {
            return detail;
        }
    }

    private static final class PhonePrefix
    {
        private final String prefix;
        private final String carrier;

        private PhonePrefix(String prefix, String carrier)
        {
            this.prefix = prefix;
            this.carrier = carrier;
        }
    }

    private static final class Region
    {
        private final String code;
        private final String name;

        private Region(String code, String name)
        {
            this.code = code;
            this.name = name;
        }
    }

    private static final class BankPrefix
    {
        private final String prefix;
        private final String bankName;

        private BankPrefix(String prefix, String bankName)
        {
            this.prefix = prefix;
            this.bankName = bankName;
        }
    }
}
